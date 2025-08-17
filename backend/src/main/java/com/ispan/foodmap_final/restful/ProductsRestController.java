package com.ispan.foodmap_final.restful;
import java.io.IOException;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.dto.ProductsDto;
import com.ispan.foodmap_final.model.Products;
import com.ispan.foodmap_final.service.ProductsService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@CrossOrigin(origins = "http://localhost:5173") 
@RestController
@RequestMapping("/api/products")
@Tag(name="菜單管理", description="用來管理菜單資料")
public class ProductsRestController {
    
    @Autowired 
    private ProductsService productsService;
    
	
	@GetMapping 
	@Operation(summary = "顯示所有菜單&關鍵字查詢" ,description = "顯示所有菜單&關鍵字查詢")
	@ApiResponse(responseCode = "200", description = "顯示所有菜單&關鍵字查詢成功")
	public List<ProductsDto> getProducts(@RequestParam(required = false) String keyword) {
		List<ProductsDto> products;
		if(keyword != null) {
			products = productsService.searchProductsByKeyword(keyword);
			System.out.println(keyword);
		}else {
			products = productsService.findAllProducts();
			System.out.println("成功");
		}
		
		return products;
	}
	

	@GetMapping("/GET/products/byStore/{storeId}") 
	@Operation(summary = "根據店家ID查詢菜單" ,description = "根據店家ID查詢菜單")
	@ApiResponse(responseCode = "200", description = "根據店家ID查詢菜單成功")
	public ResponseEntity<List<ProductsDto>> findByStoreId(@PathVariable Integer storeId) {
		
				System.out.println(storeId);
				List<ProductsDto> products= productsService.findByStoreId(storeId);
				return ResponseEntity.ok(products);
				
			}
	
	@GetMapping("/GET/products/byProduct/{id}") 
	@Operation(summary = "根據商品ID查找商品" ,description = "根據商品ID查找商品")
	@ApiResponse(responseCode = "200", description = "根據商品ID查找商品成功")
	public ResponseEntity<Optional<Products>> findByProductId(@PathVariable Integer id) {
		
		Optional<Products> products= productsService.findProductsById(id);
			return ResponseEntity.ok(products);
			}
	

	@PostMapping("/POST/products/{storeId}") 
	@Operation(summary = "根據店家ID新增商品" ,description = "根據店家ID新增商品")
	@ApiResponse(responseCode = "200", description = "根據店家ID新增商品成功")
	public ResponseEntity<Products> addProductPost(@RequestBody Products product,
								@PathVariable Integer storeId)throws IOException
			 {
		
		Products insert = productsService.addProduct(storeId, product);
		return ResponseEntity.ok(product);
	}
	
	@PutMapping("/PUT/products/{id}") 
	@Operation(summary = "根據商品ID修改資料" ,description = "根據商品ID修改資料")
	@ApiResponse(responseCode = "200", description = "修改產品資料成功")
	public ResponseEntity<Products> editProdcutsPost(@PathVariable Integer id,//以實際ID為準，前端傳進來的ID不一定是實際ID
												@RequestBody Products products // 接收表單資料的目標物件，自動填充到store物件
			) {
		
		Optional<Products> productsOp = productsService.findProductsById(id);
				
		if(productsOp.isPresent()) {
			//編輯前端更新的資料
			Products editProducts = productsService.editProductById(products,id).get();
			// 儲存從前端更新後的資料
			productsService.saveProducts(editProducts);
			
			return ResponseEntity.ok(products);
		}
			return ResponseEntity.notFound().build();
	}
	
	@DeleteMapping("/DELETE/products/{id}") // 左邊網址上的storeId，不是javabean
	@Operation(summary = "刪除產品資料" ,description = "刪除產品資料")
	@ApiResponse(responseCode = "204", description = "刪除產品資料成功")
	public ResponseEntity<Void> deleteProdcuts(@PathVariable Integer id) {
		
		
		Optional<Products> productsOp = productsService.findProductsById(id);
		
		if(productsOp.isPresent()) {
			productsService.deleteProductById(id);
		
		return ResponseEntity.noContent().build();
	
	}
		return  ResponseEntity.notFound().build();
	}
	
}
