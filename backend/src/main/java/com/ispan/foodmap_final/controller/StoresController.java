package com.ispan.foodmap_final.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ispan.foodmap_final.dto.order.OrderDetailResponseDto;
import com.ispan.foodmap_final.dto.order.OrderResponseDto;
import com.ispan.foodmap_final.dto.order.SalesPointDto;
import com.ispan.foodmap_final.dto.store.DashboardSummaryDto;
import com.ispan.foodmap_final.dto.store.NearbyStoreDto;
import com.ispan.foodmap_final.dto.store.StoreRegisterDto;
import com.ispan.foodmap_final.dto.store.StoreStatusDto;
import com.ispan.foodmap_final.dto.store.StoresDto;
import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.repository.StoresRepository;
import com.ispan.foodmap_final.service.OrderDetailService;
import com.ispan.foodmap_final.service.OrderService;
import com.ispan.foodmap_final.service.StoresService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/stores")
@Tag(name = "店家管理", description = "用來管理店家資料")

public class StoresController {

	@Autowired
	private StoresService storesService;

	@Autowired
	private StoresRepository storesRepo;

	@Autowired
	private OrderService orderService;

	@Autowired
	private OrderDetailService orderDetailService;

	// TODO 分頁查詢尚未實作
	@GetMapping
	@Operation(summary = "顯示所有店家&關鍵字查詢&類別查詢", description = "顯示所有店家&關鍵字查詢&類別查詢")
	@ApiResponse(responseCode = "200", description = "查詢成功")
	public List<StoresDto> getStores(@RequestParam(required = false) String keyword,
			@RequestParam(required = false) Integer categoryId) {

		return storesService.findStores(categoryId, keyword);
	}

	@GetMapping("/GET/stores/{id}")
	@Operation(summary = "根據ID尋找店家", description = "根據ID尋找店家")
	@ApiResponse(responseCode = "200", description = "根據ID尋找店家成功")
	public ResponseEntity<Stores> findById(@PathVariable Integer id) {

		Optional<Stores> store = storesService.findStoresById(id);
		if (store.isPresent()) {

			Stores stores = store.get();

			return ResponseEntity.ok(stores);

		}

		return ResponseEntity.notFound().build();
	}

	@GetMapping("/GET/admin/stores")
	@Operation(summary = "查看自家店家資料", description = "查看自家店家資料")
	@ApiResponse(responseCode = "200", description = "查看自家店家資料成功")
	public ResponseEntity<StoresDto> adminFindById(HttpServletRequest request) {

		Integer storeId = (Integer) request.getAttribute("storeId");
		StoresDto dto = storesService.adminFindStoresById(storeId);
		return ResponseEntity.ok(dto);
	}

	@PostMapping("/POST/stores")
	@Operation(summary = "新增店家", description = "新增店家")
	@ApiResponse(responseCode = "200", description = "新增店家成功")
	public ResponseEntity<StoresDto> addStore(@RequestPart("store") StoreRegisterDto storeRegisterDto,
			@RequestPart(value = "photo", required = false) MultipartFile photo,
			@RequestAttribute("userId") Integer userId) throws IOException {
		storeRegisterDto.setUserId(userId);
		Stores stores = storesService.addStore(storeRegisterDto, photo); // Service 回傳 Entity
		StoresDto responseDto = storesService.convertToDto(stores);// Service 回傳 Entity

		return ResponseEntity.ok(responseDto);
	}

	@GetMapping("/{id}/photo") // 讀取照片控制
	public ResponseEntity<byte[]> getStorePhoto(@PathVariable Integer id) {
		Stores store = storesRepo.findById(id).orElseThrow(() -> new RuntimeException("找不到指定的店家 ID " + id));

		if (store.getPhoto() == null) {
			return ResponseEntity.notFound().build();
		}

		Tika tika = new Tika(); // 有在pom檔引用Tika，可以根據檔案內容自動判斷檔案類型
		String mimeType = tika.detect(store.getPhoto());

		return ResponseEntity.ok().header("Content-Type", mimeType) // 或改成 image/png
				.body(store.getPhoto());
	}

	// 超管使用
	@PutMapping("/PUT/super/store/{id}")
	@Operation(summary = "超管使用根據ID修改店家資料", description = "超管使用根據ID修改店家資料")
	@ApiResponse(responseCode = "200", description = "超管使用根據ID修改店家資料成功")
	public ResponseEntity<StoresDto> superEditStorePost(@PathVariable Integer id, // 以實際ID為準，前端傳進來的ID不一定是實際ID
			@RequestPart("store") StoresDto storesDto, // 接收表單資料的目標物件，自動填充到store物件
			@RequestPart(value = "photo", required = false) MultipartFile photo) throws IOException {

		Stores updatedStore = storesService.superAdminEditStoreById(id, storesDto, photo);
		StoresDto responseDto = storesService.convertToDto(updatedStore);
		return ResponseEntity.ok(responseDto);

	}

	@PutMapping("/PUT/store")
	@Operation(summary = "根據ID修改店家資料", description = "根據ID修改店家資料")
	@ApiResponse(responseCode = "200", description = "根據ID修改店家資料成功")
	public ResponseEntity<StoresDto> editStorePost(@RequestPart("store") StoresDto storesDto, // 接收表單資料的目標物件，自動填充到store物件
			@RequestPart(value = "photo", required = false) MultipartFile photo, HttpServletRequest request)
			throws IOException {

		Integer storeId = (Integer) request.getAttribute("storeId");
		Stores updatedStore = storesService.editStoreById(storesDto, photo, storeId);
		StoresDto responseDto = storesService.convertToDto(updatedStore);
		return ResponseEntity.ok(responseDto);
	}

	// 0825 新增回傳值為StoresDto
	@GetMapping("/{stordId}")
	@Operation(summary = "根據ID尋找店家", description = "根據ID尋找店家")
	@ApiResponse(responseCode = "200", description = "根據ID尋找店家成功")
	public ResponseEntity<StoresDto> findByStoreId(@PathVariable Integer stordId) {

		Optional<Stores> store = storesService.findStoresById(stordId);

		if (store.isPresent()) {

			Stores stores = store.get();
			StoresDto responseDto = storesService.convertToDto(stores);// Service 回傳 Entity
			return ResponseEntity.ok(responseDto);
		}

		return ResponseEntity.notFound().build();
	}

	// 待確認(亭雅/苔英)
//	@PutMapping("/PUT/store/{id}")
//	@Operation(summary = "根據ID修改店家資料", description = "根據ID修改店家資料")
//	@ApiResponse(responseCode = "200", description = "根據ID修改店家資料成功")
//	public ResponseEntity<StoresDto> editStorePost(@PathVariable Integer id, // 以實際ID為準，前端傳進來的ID不一定是實際ID
//			@RequestPart("store") StoresDto storesDto, // 接收表單資料的目標物件，自動填充到store物件
//			@RequestPart(value = "photo", required = false) MultipartFile photo) throws IOException {
//
//		Stores updatedStore = storesService.editStoreById(id, storesDto, photo);
//		StoresDto responseDto = storesService.convertToDto(updatedStore);
//		return ResponseEntity.ok(responseDto);
//
//	}

	// 超管使用
	@DeleteMapping("/DELETE/stores/{id}") // 左邊網址上的storeId，不是javabean
	@Operation(summary = "根據ID刪除店家資料", description = "根據ID刪除店家資料")
	@ApiResponse(responseCode = "204", description = "根據ID刪除店家資料成功")
	public ResponseEntity<Void> deleteStore(@PathVariable Integer id) {

		Optional<Stores> storesOp = storesService.findStoresById(id);

		if (storesOp.isPresent()) {
			storesService.deleteStoresById(id);

			return ResponseEntity.noContent().build();

		}

		return ResponseEntity.notFound().build();
	}

	@GetMapping("/GET/dashboard")
	@Operation(summary = "店家後台首頁顯示數據", description = "店家後台首頁顯示數據")
	@ApiResponse(responseCode = "200", description = "店家後台首頁顯示數據成功")
	public ResponseEntity<?> getDashboardSummary(HttpServletRequest request) {
		Integer storeId = (Integer) request.getAttribute("storeId");
		System.out.println("storeId:"+storeId);
		try {
			DashboardSummaryDto summary = storesService.getSummary(storeId);
			return ResponseEntity.ok(summary);
		} catch (Exception e) {
			e.printStackTrace(); // 印出錯誤
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("伺服器錯誤：" + e.getMessage());
		}

	}

	// 店家讀取自家所有訂單 亭雅
	@GetMapping("/GET/order")
	public ResponseEntity<List<OrderResponseDto>> getStoreOrder(HttpServletRequest request) {
		Integer storeId = (Integer) request.getAttribute("storeId");
		return ResponseEntity.ok(orderService.findStoreOrder(storeId));
	}

	// 店家讀取自家訂單明細 亭雅
	// 0831苔英：因應service調整，將Integer型別改成String(這裡的orderId實際上是hashId，維持orderId好處是不用修改前端的敘述故保留)
	// 若有其他orderId的調整可仿照
	@GetMapping("/GET/order/details/{orderId}")
	public ResponseEntity<List<OrderDetailResponseDto>> getStoreOrderDetails(@PathVariable String orderId,
			HttpServletRequest request) {
		Integer storeId = (Integer) request.getAttribute("storeId");
		return ResponseEntity.ok(orderDetailService.findStoreOrderDetails(storeId, orderId));

	}

	// 店家接單 亭雅
	@PutMapping("/orders/{orderId}/accept")
	@Operation(summary = "店家接單")
	public ResponseEntity<OrderResponseDto> acceptOrder(@PathVariable String orderId, HttpServletRequest request) {
		Integer storeId = (Integer) request.getAttribute("storeId"); // 從 JWT/Interceptor 取出目前店家的 storeId
		OrderResponseDto dto = storesService.acceptOrder(orderId, storeId, "店家已接單");
		return ResponseEntity.ok(dto);
	}

	// 今日訂單 亭雅
	@GetMapping("/GET/today/orders")
	public ResponseEntity<List<OrderResponseDto>> getTodayOrders(HttpServletRequest request) {
		Integer storeId = (Integer) request.getAttribute("storeId"); // 從 JWT 拿店家 ID
		return ResponseEntity.ok(orderService.getTodayOrders(storeId));
	}

	// 歷史訂單 亭雅
	@GetMapping("/GET/history/orders")
	public ResponseEntity<List<OrderResponseDto>> getHistoryOrders(HttpServletRequest request) {
		Integer storeId = (Integer) request.getAttribute("storeId");
		return ResponseEntity.ok(orderService.getHistoryOrders(storeId));
	}

	// 儀表板7日內銷售數據 亭雅
	@GetMapping("/GET/analytics/last7days")
	public ResponseEntity<List<SalesPointDto>> getLast7DaysSales(HttpServletRequest request) {
		Integer storeId = (Integer) request.getAttribute("storeId");
		return ResponseEntity.ok(storesService.getLast7DaysSales(storeId));
	}

	// 店家暫停營業
	@PutMapping("/PUT/close")
	public ResponseEntity<String> setStoreClose(HttpServletRequest request) {

		Integer storeId = (Integer) request.getAttribute("storeId");
		try {
			storesService.unOpenStore(storeId); // 若找不到或非本人會丟例外

			return ResponseEntity.ok("已暫停營業");

		} catch (NoSuchElementException e) {

			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("找不到該商家");

		} catch (SecurityException e) {

			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("您無權操作此動作");

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("系統錯誤，請稍後再試");
		}
	}

	// 查看DB目前狀態並帶回前端
	@GetMapping("/GET/status")
	public ResponseEntity<StoreStatusDto> getStoreStatus(HttpServletRequest request) {
		  Integer storeId = (Integer) request.getAttribute("storeId");
		    if (storeId == null) {
		        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		    }
		    StoreStatusDto status = storesService.isStoreOpen(storeId);
		    return ResponseEntity.ok(status);
	}

	// 店家恢復營業
	@PutMapping("/PUT/open")
	public ResponseEntity<String> setStoreOpen(HttpServletRequest request) {

		Integer storeId = (Integer) request.getAttribute("storeId");
		try {
			storesService.openStore(storeId);

			return ResponseEntity.ok("已恢復營業");

		} catch (NoSuchElementException e) {

			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("找不到該商家");

		} catch (SecurityException e) {

			return ResponseEntity.status(HttpStatus.FORBIDDEN).body("您無權操作此動作");

		} catch (Exception e) {

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("系統錯誤，請稍後再試");
		}
	}
	

	/**
	 * 根據校區名稱查詢附近店家清單。
	 *
	 * <p>
	 * 使用此 API 可取得指定校區（如台科大、台大等）附近的所有店家資料，回傳店家經緯度資訊，可供前端地圖標記使用。
	 * </p>
	 *
	 * @param campus 校區名稱（例如：「台科大」、「台大」等）
	 * @return 店家清單（含店名、地址、座標等資訊）
	 */
	@GetMapping("/campus")
	public ResponseEntity<List<NearbyStoreDto>> getStoresByCampus(@RequestParam String campus) {
	    List<Stores> stores = storesRepo.findByNearbyCampus(campus);

	    List<NearbyStoreDto> result = new ArrayList<>();

	    if (stores != null && !stores.isEmpty()) {
	        for (Stores store : stores) {
	            NearbyStoreDto dto = new NearbyStoreDto();
	            dto.setId(store.getId());
	            dto.setStoreName(store.getName());
	            dto.setAddress(store.getAddress());
	            dto.setLatitude(store.getLatitude());
	            dto.setLongitude(store.getLongitude());
	            dto.setDistance(0.0); // 校區分類不需計算距離
	            
	            if (store.getPhoto() != null) {
	                String base64 = Base64.getEncoder().encodeToString(store.getPhoto());
	                dto.setPhotoBase64("data:image/png;base64," + base64);
	            }
	            
	            result.add(dto);
	        }
	        return ResponseEntity.ok(result); // 有資料時正常回傳
	    } else {
	        return ResponseEntity.ok(new ArrayList<>()); // 沒資料回傳空陣列也正常（不報錯）
	    }
	}
	
}
