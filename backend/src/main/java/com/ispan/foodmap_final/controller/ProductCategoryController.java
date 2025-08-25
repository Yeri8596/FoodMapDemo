package com.ispan.foodmap_final.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.dto.product.ProductsDto;
import com.ispan.foodmap_final.model.ProductCategory;
import com.ispan.foodmap_final.service.ProductCategoryService;
import com.ispan.foodmap_final.service.ProductsService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@CrossOrigin(origins = "http://localhost:5173") 
@RestController
@RequestMapping("/api/product-categories")
@Tag(name="產品類別管理", description="用來管理產品類別資料")
public class ProductCategoryController {
	
	@Autowired
	private ProductCategoryService productCategoryService;
	
	@Autowired
	private ProductsService productsService;
	
	@GetMapping
	@Operation(summary = "搜尋全部產品類別" ,description = "搜尋全部產品類別")
	@ApiResponse(responseCode = "200", description = "搜尋全部產品類別成功")
	public List<ProductCategory> getProductCategory(){
		List<ProductCategory> productCategory
		= productCategoryService.findAllProductCategory();
		
		return productCategory;
	}
	
	@GetMapping("/GET/product-categories/{categoryId}")
	@Operation(summary = "搜尋產品類別底下產品" ,description = "搜尋產品類別底下產品")
	@ApiResponse(responseCode = "200", description = "搜尋產品類別底下產品成功")
	public List<ProductsDto> findProductsByProductCategory(@PathVariable Integer categoryId){
		
		List<ProductsDto> products
		= productsService.searchProductsByCategory(categoryId);
		return products;

	}
	
	@PostMapping("/POST/product-categories") 
	@Operation(summary = "新增產品類別" ,description = "新增產品類別")
	@ApiResponse(responseCode = "200", description = "新增產品類別成功")
	public ResponseEntity<ProductCategory> addCategory(@RequestBody ProductCategory productCategory){
		
		ProductCategory insert = productCategoryService.addProductCategory(productCategory);
		return ResponseEntity.ok(insert);
		
	}

	@PutMapping("/PUT/product-categories/{id}")
	@Operation(summary = "根據產品類別ID修改資料" ,description = "根據產品類別ID修改資料")
	@ApiResponse(responseCode = "200", description = "根據產品類別ID修改資料")
	public ResponseEntity<ProductCategory> editStoreCategoryById(@PathVariable Integer id,
			@RequestBody ProductCategory productCategory){
		Optional <ProductCategory> productCategoryOp = productCategoryService.findCategoryById(id);
		if(productCategoryOp.isPresent()) {
			
		ProductCategory editCategory = productCategoryService.editProductCategoryById(productCategory,id).get();
		
		productCategoryService.saveProductCategory(editCategory);
		
		return ResponseEntity.ok(editCategory);
		
		}
		return ResponseEntity.notFound().build();
	}

	@DeleteMapping("/DELETE/product-categories/{id}")
	@Operation(summary = "刪除產品類別資料" ,description = "刪除產品類別資料")
	@ApiResponse(responseCode = "204", description = "刪除產品類別資料成功")
	public ResponseEntity<Void> deleteProductCategory(@PathVariable Integer id){
		Optional <ProductCategory> productCategoryOp = productCategoryService.findCategoryById(id);
		if(productCategoryOp.isPresent()) {
			
			productCategoryService.deleteCategoryById(id);
			
			return ResponseEntity.noContent().build();
		}
		return ResponseEntity.notFound().build();

	}
}
