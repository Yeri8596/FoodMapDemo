package com.ispan.foodmap_final.controller;
import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.ispan.foodmap_final.dto.product.ProductsDto;
import com.ispan.foodmap_final.model.Products;
import com.ispan.foodmap_final.repository.ProductsRespository;
import com.ispan.foodmap_final.service.ProductsService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@CrossOrigin(origins = "http://localhost:5173") 
@RestController
@RequestMapping("/api/products")
@Tag(name="菜單管理", description="用來管理菜單資料")
public class ProductsController {
    
    @Autowired 
    private ProductsService productsService;
    
	@Autowired
	private ProductsRespository productsRepo;
    
	@GetMapping 
	@Operation(summary = "顯示所有菜單&關鍵字查詢" ,description = "顯示所有菜單&關鍵字查詢")
	@ApiResponse(responseCode = "200", description = "顯示所有菜單&關鍵字查詢成功")
	public List<ProductsDto> getProducts(
										@RequestParam(required = false) String keyword,
										@RequestParam(required = false) Integer categoryId
			) {
		System.out.println(keyword);
		return productsService.findProductsByStoreId(categoryId, keyword);

	}
	
	@GetMapping ("/GET/productsunavaliable")
	@Operation(summary = "顯示已下架菜單&關鍵字查詢" ,description = "顯示已下架菜單&關鍵字查詢")
	@ApiResponse(responseCode = "200", description = "顯示已下架菜單&關鍵字查詢成功")
	public List<ProductsDto> getUnavaliableProducts(
										@RequestParam(required = false) String keyword,
										@RequestParam(required = false) Integer categoryId
			) {
		return productsService.findProductsUnavaliableByStoreId(categoryId, keyword);

	}

	
	@GetMapping("/GET/products/{id}") 
	@Operation(summary = "根據商品ID查找商品" ,description = "根據商品ID查找商品")
	@ApiResponse(responseCode = "200", description = "根據商品ID查找商品成功")
	public ResponseEntity<ProductsDto> findByProductId(@PathVariable Integer id) 
		{
		
	    Optional<Products> productOptional = productsService.findProductsById(id);

		if (productOptional.isPresent()) {
	        //  從資料庫中找到 Entity
	        Products productEntity = productOptional.get();
	        //  將 Entity 轉換為 DTO
	        ProductsDto responseDto = productsService.convertToDto(productEntity);
	        //  回傳 DTO
	        return ResponseEntity.ok(responseDto);
	    } else {
	        // 如果找不到，回傳 404
	        return ResponseEntity.notFound().build();
	    }
			
	}
	

	@PostMapping("/POST/products") 
	@Operation(summary = "根據店家ID新增商品" ,description = "根據店家ID新增商品")
	@ApiResponse(responseCode = "200", description = "根據店家ID新增商品成功")
	public ResponseEntity<ProductsDto> addProductPost(@RequestPart("product") ProductsDto productDto,
													@RequestPart(value = "image", required = false)MultipartFile image)
			throws IOException{
	
        Products savedProduct = productsService.addProduct(productDto, image);
        ProductsDto responseDto = productsService.convertToDto(savedProduct);

        return ResponseEntity.ok(responseDto);
	}
	
	@PutMapping("/PUT/products/{id}") 
	@Operation(summary = "根據商品ID修改資料" ,description = "根據商品ID修改資料")
	@ApiResponse(responseCode = "200", description = "修改產品資料成功")
	public ResponseEntity<ProductsDto> editProdcutsPost(
												@PathVariable Integer id,//以實際ID為準，前端傳進來的ID不一定是實際ID
												@RequestPart("product") ProductsDto productDto,
												@RequestPart(value = "image", required = false) MultipartFile image
			) throws IOException {
		
        Products updatedProductEntity = productsService.editProductById(id, productDto, image);

        ProductsDto responseDto = productsService.convertToDto(updatedProductEntity); 

        return ResponseEntity.ok(responseDto);
		}

	
	@DeleteMapping("/DELETE/products/{id}") // 左邊網址上的storeId，不是javabean，軟刪除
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
	
	
	@GetMapping("/GET/DELETE/products") // 左邊網址上的storeId，不是javabean，軟刪除
	@Operation(summary = "查看刪除產品資料" ,description = "查看刪除產品資料")
	@ApiResponse(responseCode = "200", description = "查看刪除產品資料成功")
	public List<ProductsDto> deleteProdcuts(
											@RequestParam(required = false) Integer categoryId,
											@RequestParam(required = false) String keyword
			) {
		
		return productsService.findDeletedProductsByStoreId(categoryId, keyword);

	}
	
	@PutMapping("/PUT/{id}/deleteproducts")
	@Operation(summary = "復原刪除產品" ,description = "復原刪除產品")
	@ApiResponse(responseCode = "200", description = "復原刪除產品成功")
	public ResponseEntity<String> setProduct(@PathVariable Integer id) {
	  
		try {
	        productsService.SetProduct(id);  // 若找不到或非本人會丟例外
	        
	        return ResponseEntity.ok("商品已成功復原");
	        
	    } catch (NoSuchElementException e) {
	    	
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("找不到該商品");
	        
	    } catch (SecurityException e) {
	    	
	        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("您無權復原此商品");
	        
	    } catch (Exception e) {
	    	
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("系統錯誤，請稍後再試");
	    }
	}
	
	
	@PutMapping("/PUT/{id}/unavailability")
	@Operation(summary = "下架產品" ,description = "下架產品")
	@ApiResponse(responseCode = "204", description = "下架產品成功")
	public ResponseEntity<String> setProductUnavailability(@PathVariable Integer id) {
	  
		try {
	        productsService.unavailableProduct(id);  // 若找不到或非本人會丟例外
	        
	        return ResponseEntity.ok("商品已成功下架");
	        
	    } catch (NoSuchElementException e) {
	    	
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("找不到該商品");
	        
	    } catch (SecurityException e) {
	    	
	        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("您無權下架此商品");
	        
	    } catch (Exception e) {
	    	
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("系統錯誤，請稍後再試");
	    }
	}
	
	@PutMapping("/PUT/{id}/availability")
	@Operation(summary = "下架產品重新上架" ,description = "下架產品重新上架")
	@ApiResponse(responseCode = "200", description = "重新上架成功")
	public ResponseEntity<String> setProductAvailability(@PathVariable Integer id) {
	  
		try {
	        productsService.availableProduct(id);  // 若找不到或非本人會丟例外
	        
	        return ResponseEntity.ok("商品已成功上架");
	        
	    } catch (NoSuchElementException e) {
	    	
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("找不到該商品");
	        
	    } catch (SecurityException e) {
	    	
	        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("您無權上架此商品");
	        
	    } catch (Exception e) {
	    	
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("系統錯誤，請稍後再試");
	    }
	}
	
	@GetMapping("/{id}/photo") //讀取照片控制
	public ResponseEntity<byte[]> getProductPhoto(@PathVariable Integer id) {
	    Products products = productsRepo.findById(id)
	            .orElseThrow(() -> new RuntimeException("找不到指定的商品 ID " + id));

	    if (products.getImage() == null) {
	        return ResponseEntity.notFound().build();
	    }
	    
	    Tika tika = new Tika(); //有在pom檔引用Tika，可以根據檔案內容自動判斷檔案類型
	    String mimeType = tika.detect(products.getImage());


	    return ResponseEntity.ok()
	            .header("Content-Type", mimeType) // 或改成 image/png
	            .body(products.getImage());
	}
	
	
}
