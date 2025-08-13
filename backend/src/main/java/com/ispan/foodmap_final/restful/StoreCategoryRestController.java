package com.ispan.foodmap_final.restful;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.model.StoreCategory;
import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.service.StoreCategoryService;
import com.ispan.foodmap_final.service.StoresService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/store-categories")
@Tag(name="商家類別管理", description="用來管理商家類別資料")
public class StoreCategoryRestController {
	
	@Autowired
	private StoreCategoryService storeCategoryService;
	
	@Autowired
	private StoresService storesService;
	
	@GetMapping
	@Operation(summary = "搜尋全部商家類別" ,description = "搜尋全部商家類別")
	@ApiResponse(responseCode = "200", description = "搜尋全部商家類別成功")
	public List<StoreCategory> getStoreCategory(){
		List<StoreCategory> storeCategory
		= storeCategoryService.findStoreCategory();
		
		return storeCategory;
	}
	
	@PostMapping("/POST/store-categories") 
	@Operation(summary = "新增商家類別" ,description = "新增商家類別")
	@ApiResponse(responseCode = "200", description = "新增商家類別成功")
	public ResponseEntity<StoreCategory> addCategory(@RequestBody StoreCategory storeCategory){
		
		StoreCategory insert = storeCategoryService.addStoreCategory(storeCategory);
		return ResponseEntity.ok(insert);
		
	}
	
	@GetMapping("/GET/store-categories/{categoryId}")
	@Operation(summary = "搜尋類別底下商家" ,description = "搜尋類別底下商家")
	@ApiResponse(responseCode = "200", description = "搜尋類別底下商家成功")
	public ResponseEntity<List<Stores>> findStoreByStoreCategory(@PathVariable Integer categoryId){
		
		List<Stores> stores= storesService.searchStoreByCategory(categoryId);
		
		return ResponseEntity.ok(stores);

	}
	
	@PutMapping("/PUT/store-categories/{id}") 
	@Operation(summary = "根據類別ID修改名稱" ,description = "根據類別ID修改名稱")
	@ApiResponse(responseCode = "200", description = "根據類別ID修改名稱成功")
	public ResponseEntity<StoreCategory> editStoreCategoryPost(@PathVariable Integer id,//以實際ID為準，前端傳進來的ID不一定是實際ID
														@RequestBody StoreCategory storeCategory // 接收表單資料的目標物件，自動填充到store物件
			) {
		
		Optional<StoreCategory> storeCategoryOp = storeCategoryService.findStoreCategoryById(id);
				
		if(storeCategoryOp.isPresent()) {
			
			//編輯前端更新的資料
			StoreCategory editCategory = storeCategoryService.editStoreCategoryById(storeCategory, id).get();
			
			storeCategoryService.saveStoreCategory(editCategory);
			
			return ResponseEntity.ok(editCategory);
		}
			return ResponseEntity.notFound().build();
	}
	
	@DeleteMapping("/DELETE /store-categories/{id}")
	@Operation(summary = "刪除類別資料" ,description = "刪除類別資料")
	@ApiResponse(responseCode = "204", description = "刪除類別資料成功")
	public ResponseEntity<Void> deleteStoreCategory(@PathVariable Integer id)
	
	{
		Optional<StoreCategory> storeCategoryOp = storeCategoryService.findStoreCategoryById(id);
			if(storeCategoryOp.isPresent()) {
			
			storeCategoryService.deleteCategoryById(id);
			
			return ResponseEntity.noContent().build();
		}
			return ResponseEntity.notFound().build();
	}
}
	

