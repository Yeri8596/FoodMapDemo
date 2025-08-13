package com.ispan.foodmap_final.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ispan.foodmap_final.model.StoreCategory;
import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.repository.StoresRepository;


@Service
public class StoresService {

	@Autowired
	private StoresRepository storesRepo;
	
	@Autowired
	private StoreCategoryService storeCategoryService;
	
	public Stores saveStore(Stores storesToSave) { // 將參數名稱改為 storeToSave 更清晰
		return storesRepo.save(storesToSave); // 直接呼叫 JpaRepository 的 save 方法
	}

	public Stores addStore(Stores storeFromUsers) {

		Stores stores = new Stores();

		stores.setName(storeFromUsers.getName());
		stores.setDescription(storeFromUsers.getDescription());
		stores.setAddress(storeFromUsers.getAddress());
		stores.setPhone(storeFromUsers.getPhone());
		stores.setPhoto(storeFromUsers.getPhoto());
		stores.setOpeningTime(storeFromUsers.getOpeningTime());
		stores.setClosingTime(storeFromUsers.getClosingTime());
		String joinedDayOff = String.join(",", storeFromUsers.getDayOff());
		stores.setDayOff(joinedDayOff);
		stores.setStoreCategory(storeFromUsers.getStoreCategory());
		
		return storesRepo.save(stores);

	}

	public Optional<Stores> findStoresById(Integer id) {
		
		return storesRepo.findById(id);
	}
	
	 public List<Stores> findAllStores() {
	        // 直接調用 StoresRepository 的 findAll() 方法
	        return storesRepo.findAll();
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
			
			
			return storesOp;
		}
		return null;
	}
	
	public void deleteStoresById(Integer id)  {//不用回傳值，執行刪除動作後，不需要回傳任何物件
		storesRepo.deleteById(id);
	}
	
	public List<Stores> searchStoresByKeyword(String keyword) { //關鍵字查詢
		return storesRepo.searchStoresByKeyword(keyword);
	}
	
	public List<Stores> searchStoreByCategory(Integer categoryId) { 
		
		Optional <StoreCategory> storeCategory = storeCategoryService.findStoreCategoryById(categoryId);
		
		if(storeCategory.isPresent()) {
			
			return storesRepo.searchStoreByCategory(categoryId);
		}
		
		return null;
	}

}