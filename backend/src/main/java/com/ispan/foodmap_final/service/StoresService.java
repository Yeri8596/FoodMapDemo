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
	
	 public List<StoresDto> findAllStores() {
		 List<Stores> stores = storesRepo.findAll();
	        return stores.stream()
	                     .map(this::convertToDto)
	                     .collect(Collectors.toList());
	    }
	    
	
	 public StoresDto convertToDto(Stores store) {
		 StoresDto dto = new StoresDto();
		 dto.setId(store.getId());
		 dto.setName(store.getName());
		 dto.setAddress(store.getAddress());
		 dto.setPhone(store.getPhone());
		 dto.setDescription(store.getDescription());
		 dto.setClosingTime(store.getClosingTime());
		 dto.setOpeningTime(store.getOpeningTime());
		 dto.setDayOff(store.getDayOff());
		 dto.setStoreCategoryId(store.getStoreCategory().getId());
		 
		// 如果圖片是存 DB (byte[])，就提供一個下載 API
		 if (store.getPhoto() != null) {
		        dto.setPhotoUrl("http://localhost:8080/api/stores/" + store.getId() + "/photo");
		 } else {
		        dto.setPhotoUrl(null);
		}
		 return dto;
	 }
	 
	@Transactional //此方式不透過spring JPA操作，所以要Transactional
	public Optional<Stores> editStoreById(Stores storeFromUser,Integer id) {
		
		Optional<Stores> storesOp = storesRepo.findById(id);
		
		if(storesOp.isPresent()) {//假如有就get出來
			Stores storesToDb = storesOp.get();
			storesToDb.setName(storeFromUser.getName());
			storesToDb.setDescription(storeFromUser.getDescription());
			storesToDb.setAddress(storeFromUser.getAddress());
			storesToDb.setPhone(storeFromUser.getPhone());
			storesToDb.setPhoto(storeFromUser.getPhoto());
			storesToDb.setOpeningTime(storeFromUser.getOpeningTime());
			storesToDb.setClosingTime(storeFromUser.getClosingTime());
			String joinedDayOff = String.join(",", storeFromUser.getDayOff());
			storesToDb.setDayOff(joinedDayOff);
			storesToDb.setStoreCategory(storeFromUser.getStoreCategory());
			
			
			return storesOp;
		}
		return null;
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