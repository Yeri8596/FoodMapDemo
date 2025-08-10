package com.ispan.foodmap_final.restful;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.model.StoreCategory;
import com.ispan.foodmap_final.service.StoreCategoryService;

@RestController
@RequestMapping("/api/storeCategory")
public class StoreCategoryRestController {
	
	@Autowired
	private StoreCategoryService categoryService;
	
	@GetMapping
	public List<StoreCategory> getStoreCategory(){
		List<StoreCategory> storeCategory
		= categoryService.findStoreCategory();
		
		return storeCategory;
	}
	
	@PostMapping("/add") //新增商家類別
	public ResponseEntity<StoreCategory> addCategory(@RequestBody StoreCategory category){
		
		StoreCategory insert = categoryService.addStoreCategory(category);
		return ResponseEntity.ok(insert);
		
	}
	
}
