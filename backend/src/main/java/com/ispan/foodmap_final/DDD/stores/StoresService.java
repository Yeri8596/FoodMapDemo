package com.ispan.foodmap_final.DDD.stores;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class StoresService {

	@Autowired
	private StoresRepository storesRepo;

	public Stores addStore(String name, String description, String address, String phone,
			LocalTime openingTime, LocalTime closingTime, List<String> dayOff, byte[] photoBytes) {

		Stores stores = new Stores();
		stores.setName(name);
		stores.setDescription(description);
		stores.setAddress(address);
		stores.setPhone(phone);
		stores.setOpeningTime(openingTime);
		stores.setClosingTime(closingTime);
		stores.setPhoto(photoBytes);
		
		String joinedDayOff = String.join(",", dayOff);
		stores.setDayOff(joinedDayOff);
	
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
	public Optional<Stores> updateStoreById(Integer id, String name, String description, String address, String phone,
			byte[] photo,LocalTime openingTime, LocalTime closingTime, List<String> dayOff) {

		Optional<Stores> op = storesRepo.findById(id);
		
		if(op.isPresent()) {//假如有就get出來
			Stores stores = op.get();
			stores.setName(name);
			stores.setDescription(description);
			stores.setAddress(address);
			stores.setPhone(phone);
			stores.setPhoto(photo);
			stores.setOpeningTime(openingTime);
			stores.setClosingTime(closingTime);
			String joinedDayOff = String.join(",", dayOff);
			stores.setDayOff(joinedDayOff);
			
			if(photo!=null && photo.length>0) {
				stores.setPhoto(photo);
			}
			
			return op;
		}
		return null;
	}
	
	public void deleteStoresById(Integer id)  {//不用回傳值，執行刪除動作後，不需要回傳任何物件
		storesRepo.deleteById(id);
	}
	
	public List<Stores> searchStoresByKeyword(String keyword) { //關鍵字查詢
		return storesRepo.searchStoresByKeyword(keyword);
	}

	public Stores saveStore(Stores storeToSave) { // 將參數名稱改為 storeToSave 更清晰
        return storesRepo.save(storeToSave); // 直接呼叫 JpaRepository 的 save 方法
    }
}