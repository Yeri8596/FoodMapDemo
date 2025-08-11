package com.ispan.foodmap_final.restful;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.model.StoreCategory;
import com.ispan.foodmap_final.service.StoreCategoryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/storeCategory")
@Tag(name="商家類別管理", description="用來管理商家類別資料")
public class StoreCategoryRestController {
	
	@Autowired
	private StoreCategoryService categoryService;
	
	@GetMapping
	@Operation(summary = "搜尋全部商家類別" ,description = "搜尋全部商家類別")
	@ApiResponse(responseCode = "200", description = "搜尋全部商家類別成功")
	public List<StoreCategory> getStoreCategory(){
		List<StoreCategory> storeCategory
		= categoryService.findStoreCategory();
		
		return storeCategory;
	}
	
	@PostMapping("/add") 
	@Operation(summary = "新增商家類別" ,description = "新增商家類別")
	@ApiResponse(responseCode = "200", description = "新增商家類別成功")
	public ResponseEntity<StoreCategory> addCategory(@RequestBody StoreCategory category){
		
		StoreCategory insert = categoryService.addStoreCategory(category);
		return ResponseEntity.ok(insert);
		
	}
	
}
