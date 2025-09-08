package com.ispan.foodmap_final.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

import org.hashids.Hashids;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.ispan.foodmap_final.dto.order.OrderResponseDto;
import com.ispan.foodmap_final.dto.order.SalesPointDto;
import com.ispan.foodmap_final.dto.store.DashboardSummaryDto;
import com.ispan.foodmap_final.dto.store.NearbyStoreDto;
import com.ispan.foodmap_final.dto.store.StoreApprovalDto;
import com.ispan.foodmap_final.dto.store.StoreRegisterDto;
import com.ispan.foodmap_final.dto.store.StoreStatusDto;
import com.ispan.foodmap_final.dto.store.StoresDto;
import com.ispan.foodmap_final.model.Orders;
import com.ispan.foodmap_final.model.StoreCategory;
import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.model.Stores.ApprovalStatus;
import com.ispan.foodmap_final.model.User;
import com.ispan.foodmap_final.repository.OrdersRepositoy;
import com.ispan.foodmap_final.repository.ReviewsRepository;
import com.ispan.foodmap_final.repository.StoreCategoryRepository;
import com.ispan.foodmap_final.repository.StoresRepository;
import com.ispan.foodmap_final.repository.UserRepository;

@Service
public class StoresService {

	@Autowired
	private StoresRepository storesRepo;

	@Autowired
	private StoreCategoryRepository storeCategoryRepo;

	@Autowired
	private UserRepository userRepo;

	@Autowired
	private ReviewsRepository reviewRepo;

	@Autowired
	private OrdersRepositoy orderRepo;
	

	@Autowired
	private Hashids hashids;

	public Stores saveStore(Stores storesToSave) { // 將參數名稱改為 storeToSave 更清晰
		return storesRepo.save(storesToSave); // 直接呼叫 JpaRepository 的 save 方法
	}

	// 新增店家，會跟註冊綁在一起
	public Stores addStore(StoreRegisterDto storeRegisterDto, MultipartFile photo) {

		if (storeRegisterDto.getUserId() == null) {
			throw new IllegalArgumentException("缺少 userId，無法建立店家");
		}

		User user = userRepo.findById(storeRegisterDto.getUserId())
				.orElseThrow(() -> new RuntimeException("找不到使用者: " + storeRegisterDto.getUserId()));

		StoreCategory category = storeCategoryRepo.findById(storeRegisterDto.getStoreCategoryId())
				.orElseThrow(() -> new RuntimeException("找不到指定的店家類別 ID" + storeRegisterDto.getStoreCategoryId()));

		Stores stores = new Stores();

		stores.setName(storeRegisterDto.getName());
		stores.setDescription(storeRegisterDto.getDescription());
		stores.setAddress(storeRegisterDto.getAddress());
		stores.setPhone(storeRegisterDto.getPhone());
		stores.setOpeningTime(storeRegisterDto.getOpeningTime());
		stores.setClosingTime(storeRegisterDto.getClosingTime());
		stores.setDayOff(storeRegisterDto.getDayOff());
		stores.setUser(user);
		stores.setStoreCategory(category);
		stores.setApprovalStatus(ApprovalStatus.Pending); // 等待審核
	    stores.setOpenStatus(false);  

		if (photo != null && !photo.isEmpty()) {
			try {
				stores.setPhoto(photo.getBytes());
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}

		return storesRepo.save(stores);

	}

	// 根據ID找到店家
	public Optional<Stores> findStoresById(Integer id) {

		return storesRepo.findById(id);
	}

	// 店家只能看到自己的資料
	public StoresDto adminFindStoresById(Integer storeId) {

		Stores dto = storesRepo.findById(storeId).orElseThrow(() -> new RuntimeException("查無此店家"));
		return convertToDto(dto);
	}

	// 顯示所有店家及根據類別&關鍵字搜尋店家
	public List<StoresDto> findStores(Integer categoryId, String keyword) {

		List<Stores> result;

		boolean category = (categoryId != null);
		boolean hasKeyword = (keyword != null && !keyword.trim().isEmpty());

		if (category && hasKeyword) {
			// 同時用分類和關鍵字查詢
			result = storesRepo.searchByCategoryAndKeyword(categoryId, keyword);
		} else if (category) {
			// 只用分類查詢
			result = storesRepo.searchStoreByCategory(categoryId);
		} else if (hasKeyword) {
			// 只用關鍵字查詢
			result = storesRepo.searchStoresByKeyword(keyword);
		} else {
			// 沒有任何條件，查詢全部
			result = storesRepo.findAll();
		}
		
		//過濾營業狀態及審核狀態
		 result = result.stream()
		            .filter(s -> s.getApprovalStatus() == Stores.ApprovalStatus.Approved)
		            .filter(s -> Boolean.TRUE.equals(s.getOpenStatus()))
		            .collect(Collectors.toList());
		
		// 將查詢結果 (List<Stores>) 轉換成 DTO 列表
		return result.stream().map(this::convertToDto).collect(Collectors.toList());
	}

	public StoresDto convertToDto(Stores stores) {

		StoresDto dto = new StoresDto();
		dto.setId(stores.getId());
		dto.setName(stores.getName());
		dto.setAddress(stores.getAddress());
		dto.setPhone(stores.getPhone());
		dto.setDescription(stores.getDescription());
		dto.setClosingTime(stores.getClosingTime());
		dto.setOpeningTime(stores.getOpeningTime());
		dto.setDayOff(stores.getDayOff());
		dto.setStoreCategoryId(stores.getStoreCategory().getId());

		// 取得該店的平均評分
		Double rating = reviewRepo.findAverageRatingByStoreId(stores.getId());
		if (rating != null) {
			Double roundRating = Math.round(rating * 10.0) / 10.0;
			dto.setRating(roundRating);
		} else {
			dto.setRating(0.0);
		}
		// 取得該店評論筆數
		Integer countReviews = reviewRepo.countReviewsByStores_id(stores.getId());
		dto.setRatingCount(countReviews);

		// 如果圖片是存 DB (byte[])，就提供一個下載 API
		if (stores.getPhoto() != null) {
			dto.setPhotoUrl("http://localhost:8080/api/stores/" + stores.getId() + "/photo");
		} else {
			dto.setPhotoUrl(null);
		}
		return dto;
	}

	// 註冊DTO
	public StoreRegisterDto convertStoreRegisterToDto(Stores stores) {

		StoreRegisterDto dto = new StoreRegisterDto();
		dto.setId(stores.getId());
		dto.setName(stores.getName());
		dto.setAddress(stores.getAddress());
		dto.setPhone(stores.getPhone());
		dto.setDescription(stores.getDescription());
		dto.setClosingTime(stores.getClosingTime());
		dto.setOpeningTime(stores.getOpeningTime());
		dto.setDayOff(stores.getDayOff());
		dto.setUserId(stores.getUser() != null ? stores.getUser().getUserId() : null);// 避免空指標例外
		dto.setStoreCategoryId(stores.getStoreCategory().getId());

		// 如果圖片是存 DB (byte[])，就提供一個下載 API
		if (stores.getPhoto() != null) {
			dto.setPhotoUrl("http://localhost:8080/api/stores/" + stores.getId() + "/photo");
		} else {
			dto.setPhotoUrl(null);
		}
		return dto;
	}

	// 編輯店家 超級管理員使用
	@Transactional
	public Stores superAdminEditStoreById(Integer id, StoresDto storeDto, MultipartFile photo) throws IOException {

		// 根據 ID 從資料庫找出要更新的店家 Entity
		// .orElseThrow 會在找不到店家時直接拋出例外，讓後續程式碼不會執行，更安全
		Stores storesToDb = storesRepo.findById(id).orElseThrow(() -> new RuntimeException("找不到要更新的店家，ID: " + id));

		// 用 DTO 傳來的 categoryId，從資料庫找出對應的 StoreCategory Entity
		StoreCategory category = storeCategoryRepo.findById(storeDto.getStoreCategoryId())
				.orElseThrow(() -> new RuntimeException("找不到對應的店家類別，ID: " + storeDto.getStoreCategoryId()));

		storesToDb.setName(storeDto.getName());
		storesToDb.setDescription(storeDto.getDescription());
		storesToDb.setAddress(storeDto.getAddress());
		storesToDb.setPhone(storeDto.getPhone());
		storesToDb.setOpeningTime(storeDto.getOpeningTime());
		storesToDb.setClosingTime(storeDto.getClosingTime());
		storesToDb.setDayOff(storeDto.getDayOff());
		storesToDb.setStoreCategory(category);

		// 如果使用者有上傳「新的」照片，才更新照片欄位
		if (photo != null && !photo.isEmpty()) {
			storesToDb.setPhoto(photo.getBytes());

		}
		return storesRepo.save(storesToDb);
	}

	// 只能編輯自己店家資料
	@Transactional
	public Stores editStoreById(StoresDto storeDto, MultipartFile photo,Integer storeId) throws IOException {

		// 根據 ID 從資料庫找出要更新的店家 Entity
		// .orElseThrow 會在找不到店家時直接拋出例外，讓後續程式碼不會執行，更安全
		Stores storesToDb = storesRepo.findById(storeId)
				.orElseThrow(() -> new RuntimeException("找不到要更新的店家，ID: " + storeId));

		// 用 DTO 傳來的 categoryId，從資料庫找出對應的 StoreCategory Entity
		StoreCategory category = storeCategoryRepo.findById(storeDto.getStoreCategoryId())
				.orElseThrow(() -> new RuntimeException("找不到對應的店家類別，ID: " + storeDto.getStoreCategoryId()));

		storesToDb.setName(storeDto.getName());
		storesToDb.setDescription(storeDto.getDescription());
		storesToDb.setAddress(storeDto.getAddress());
		storesToDb.setPhone(storeDto.getPhone());
		storesToDb.setOpeningTime(storeDto.getOpeningTime());
		storesToDb.setClosingTime(storeDto.getClosingTime());
		storesToDb.setDayOff(storeDto.getDayOff());
		storesToDb.setStoreCategory(category);

		// 如果使用者有上傳「新的」照片，才更新照片欄位
		if (photo != null && !photo.isEmpty()) {
			storesToDb.setPhoto(photo.getBytes());

		}
		return storesRepo.save(storesToDb);
	}

	// 刪除店家
	public void deleteStoresById(Integer id) {
		storesRepo.deleteById(id);
	}

	// 關鍵字查詢
	public List<StoresDto> searchStoresByKeyword(String keyword) {
		List<Stores> stores = storesRepo.searchStoresByKeyword(keyword);
		return stores.stream().map(this::convertToDto).collect(Collectors.toList());
	}

	// 根據店家類別篩店家
	public List<StoresDto> searchStoreByCategory(Integer categoryId) {
		List<Stores> stores = storesRepo.searchStoreByCategory(categoryId);
		return stores.stream().map(this::convertToDto).collect(Collectors.toList());
	}

	// 超管後台顯示店家數
	public long getTotalStoresCount() {
		// 直接呼叫 JpaRepository 內建的 count() 方法
		return storesRepo.count();
	}
	
	// 店家後台主頁功能顯示
	public DashboardSummaryDto getSummary(Integer storeId) { 

		DashboardSummaryDto dto = new DashboardSummaryDto();

		dto.setRevenue(storesRepo.findTodayRevenueByStoreId(storeId)); // 今日營業額
		dto.setOrders(storesRepo.countTodayOrdersByStoreId(storeId)); // 今日訂單
		dto.setPendingOrders(storesRepo.countOrdersByStatus(storeId)); // 待處理訂單

		return dto;
	}

	@Transactional // 店家接單功能
	public OrderResponseDto acceptOrder(String hashId, Integer storeId, String note) {
		
		
		  long[] decodeLongIds = hashids.decode(hashId);
		    if (decodeLongIds.length == 0) {
		        throw new RuntimeException("無法解析訂單 ID");
		    }
		
		Integer orderId = (int) decodeLongIds[0]; 
		
		Orders orders = orderRepo.findById(orderId).orElseThrow(() -> new RuntimeException("訂單不存在: " + orderId));

		// 只能接「自己的訂單」
		if (!orders.getStores().getId().equals(storeId)) {
			throw new SecurityException("你沒有權限接這筆訂單");
		}

		// 僅允許從 PENDING → STORECONFIRMED
		if (orders.getStatus() != Orders.orderStatus.Pending
			&& orders.getStatus() != Orders.orderStatus.Paid) {
			throw new IllegalStateException("此訂單狀態不可接單: " + orders.getStatus());
		}

		orders.setStatus(Orders.orderStatus.StoreConfirmed);
		if (note != null) {
			orders.setAdminNotes(note);
		}

		orderRepo.save(orders);
		return new OrderResponseDto(orders);
	}

	public List<SalesPointDto> getLast7DaysSales(Integer storeId) {

		// 取得今天日期，近7天數據含今天，所以是6
		LocalDateTime start = LocalDate.now().minusDays(6).atStartOfDay();

		List<Object[]> rows = orderRepo.findLast7DaysSalesNative(storeId, start);

		// 把每列結果轉換成SalesPoint DTO
		return rows.stream().map(r -> {
			// r[0] 會是 java.sql.Date 或 java.time.LocalDate（依 JPA 實作）
			LocalDate date;
			Object d = r[0];
			if (d instanceof java.sql.Date)
				date = ((java.sql.Date) d).toLocalDate();
			else if (d instanceof LocalDate)
				date = (LocalDate) d;
			else
				date = LocalDate.parse(d.toString()); // 保底

			long orders = ((Number) r[1]).longValue();
			BigDecimal revenue = (r[2] == null) ? BigDecimal.ZERO : new BigDecimal(r[2].toString());
			return new SalesPointDto(date, orders, revenue);
		}).collect(Collectors.toList());
	}
	
	// 暫停營業
	public Stores unOpenStore(Integer storeId) {

		Stores stores = storesRepo.findById(storeId).orElseThrow(() -> new NoSuchElementException("找不到此店家ID: " + storeId));

		if (!stores.getId().equals(storeId)) {
			throw new SecurityException("無法暫停營業");
		}

		stores.setOpenStatus(false);
		return storesRepo.save(stores);

	}
	
	
	
	// 查看目前營業狀態
	public StoreStatusDto isStoreOpen(Integer storeId) {
	    Stores stores = storesRepo.findById(storeId)
	        .orElseThrow(() -> new NoSuchElementException("找不到此店家ID: " + storeId));
	    
	    boolean published = stores.getApprovalStatus() == Stores.ApprovalStatus.Approved;
	    boolean effectiveOpen = published && Boolean.TRUE.equals(stores.getOpenStatus());

	    StoreStatusDto dto = new StoreStatusDto();
	    dto.published = published;
	    dto.open = effectiveOpen;
	    return dto;
	}
	
	//恢復營業
	public Stores openStore(Integer storeId) {

		Stores stores = storesRepo.findById(storeId).orElseThrow(() -> new NoSuchElementException("找不到此店家ID: " + storeId));

		if (!stores.getId().equals(storeId)) {
			throw new SecurityException("無法恢復營業");
		}

		stores.setOpenStatus(true);
		return storesRepo.save(stores);

	}
	
	//查看有哪些店家申請
	public List<StoreApprovalDto> getPendingStores() {
        return storesRepo.findByApprovalStatus(ApprovalStatus.Pending);
    }

	// 給地圖用的
	public NearbyStoreDto convertToNearbyStoreDto(Stores store, double distanceKm) {
	    NearbyStoreDto dto = new NearbyStoreDto();
	    dto.setId(store.getId());
	    dto.setStoreName(store.getName());
	    dto.setAddress(store.getAddress());
	    dto.setLatitude(store.getLatitude());
	    dto.setLongitude(store.getLongitude());
	    dto.setDistance(distanceKm);

	    // 如果 DB 有圖片，轉成 Base64
	    if (store.getPhoto() != null) {
	        dto.setPhotoBase64("data:image/png;base64," +
	            Base64.getEncoder().encodeToString(store.getPhoto()));
	    }

	    return dto;
	}
	
}