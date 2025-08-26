package com.ispan.foodmap_final.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ispan.foodmap_final.dto.store.StoresDto;
import com.ispan.foodmap_final.model.StoreCategory;
import com.ispan.foodmap_final.repository.StoreCategoryRepository;
import com.ispan.foodmap_final.utils.AuthUtils;

@Service
public class StoreCategoryService {
	
	@Autowired
	private StoreCategoryRepository storeCategoryRepo;
	
	public StoreCategory saveStoreCategory(StoreCategory storeCategoryToSave) {
		return storeCategoryRepo.save(storeCategoryToSave);
	}
	
	
	public List<StoreCategory> findStoreCategory(){
		return storeCategoryRepo.findAll();
	}
	
	
	public StoreCategory addStoreCategory(StoreCategory storeCategoryFromManager) 
	{
		StoreCategory storeCategory = new StoreCategory();
		
		storeCategory.setName(storeCategoryFromManager.getName());
		storeCategory.setStores(storeCategoryFromManager.getStores());
		
		return storeCategoryRepo.save(storeCategory);
	}
	
	public Optional<StoreCategory> findStoreCategoryById(Integer id) {
		
		return storeCategoryRepo.findById(id);
	}
	
	
	
	public Optional<StoreCategory> editStoreCategoryById(StoreCategory categoryFromUser, Integer id){
		Optional<StoreCategory> categoryOp = storeCategoryRepo.findById(id);
		
		if(categoryOp.isPresent()) {
			StoreCategory categoryToDb = categoryOp.get();
			categoryToDb.setName(categoryFromUser.getName());
			categoryToDb.setStores(categoryFromUser.getStores());
			
			return categoryOp;
		}
		return null;
	}
	
	public void deleteCategoryById(Integer id) {
		storeCategoryRepo.deleteById(id);
	}
	
}
