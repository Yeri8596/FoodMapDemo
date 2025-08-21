package com.ispan.foodmap_final.service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.ispan.foodmap_final.dto.StoresDto;
import com.ispan.foodmap_final.model.StoreCategory;
import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.repository.StoreCategoryRepository;
import com.ispan.foodmap_final.repository.StoresRepository;


@Service
public class StoresService {

	@Autowired
	private StoresRepository storesRepo;
	
	 @Autowired
	  private StoreCategoryRepository storeCategoryRepo;
	
	
	public Stores saveStore(Stores storesToSave) { // 將參數名稱改為 storeToSave 更清晰
		return storesRepo.save(storesToSave); // 直接呼叫 JpaRepository 的 save 方法
	}

	public Stores addStore(StoresDto storeDto,MultipartFile photo) {

		StoreCategory category = storeCategoryRepo.findById(storeDto.getStoreCategoryId())
        .orElseThrow(() -> new RuntimeException("找不到指定的店家類別 ID"+ storeDto.getStoreCategoryId()));
        
        Stores stores = new Stores();
        
		stores.setName(storeDto.getName());
		stores.setDescription(storeDto.getDescription());
		stores.setAddress(storeDto.getAddress());
		stores.setPhone(storeDto.getPhone());
		stores.setOpeningTime(storeDto.getOpeningTime());
		stores.setClosingTime(storeDto.getClosingTime());
		String joinedDayOff = String.join(",", storeDto.getDayOff());
		stores.setDayOff(joinedDayOff);
		stores.setStoreCategory(category);
		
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

	public Optional<Stores> findStoresById(Integer id) {
		
		return storesRepo.findById(id);
	}
	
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

	        // 將查詢結果 (List<Stores>) 轉換成 DTO 列表
	        return result.stream()
	                     .map(this::convertToDto)
	                     .collect(Collectors.toList());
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
		 
		// 如果圖片是存 DB (byte[])，就提供一個下載 API
		 if (stores.getPhoto() != null) {
		        dto.setPhotoUrl("http://localhost:8080/api/stores/" + stores.getId() + "/photo");
		 } else {
		        dto.setPhotoUrl(null);
		}
		 return dto;
	 }
	 
	@Transactional //此方式不透過spring JPA操作，所以要Transactional
	public Stores editStoreById(Integer id,StoresDto storeDto,MultipartFile photo) 
			throws IOException{
		
		// 根據 ID 從資料庫找出要更新的店家 Entity
	    // .orElseThrow 會在找不到店家時直接拋出例外，讓後續程式碼不會執行，更安全
		Stores storesToDb = storesRepo.findById(id)
	            .orElseThrow(() -> new RuntimeException("找不到要更新的店家，ID: " + id));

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
	
	public void deleteStoresById(Integer id)  {//不用回傳值，執行刪除動作後，不需要回傳任何物件
		storesRepo.deleteById(id);
	}
	
	public List<StoresDto> searchStoresByKeyword(String keyword) { //關鍵字查詢
		List<Stores> stores = storesRepo.searchStoresByKeyword(keyword);
        return stores.stream()
                     .map(this::convertToDto)
                     .collect(Collectors.toList());
	}
	
//	public List<StoresDto> searchStoreByCategory(Integer categoryId) { 
		
//		Optional <StoreCategory> storeCategory =  storeCategoryRepo.findById(categoryId);
//		
//		if(storeCategory.isPresent()) {
			
//			return storesRepo.searchStoreByCategory(categoryId);
//		}
		
//		return null;
//	}
	
	 public List<StoresDto> searchStoreByCategory(Integer categoryId) {
	        List<Stores> stores = storesRepo.searchStoreByCategory(categoryId);
	        return stores.stream()
	                     .map(this::convertToDto)
	                     .collect(Collectors.toList());
	    }
	 
}