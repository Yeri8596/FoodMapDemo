package com.ispan.foodmap_final.restful;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Autowired;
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

import com.ispan.foodmap_final.dto.ProductsDto;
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
public class ProductsRestController {
    
    @Autowired 
    private ProductsService productsService;
    
	@Autowired
	private ProductsRespository productsRepo;
    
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
	

	@PostMapping("/POST/products/{storeId}") 
	@Operation(summary = "根據店家ID新增商品" ,description = "根據店家ID新增商品")
	@ApiResponse(responseCode = "200", description = "根據店家ID新增商品成功")
	public ResponseEntity<ProductsDto> addProductPost(
												@PathVariable Integer storeId,
												@RequestPart ProductsDto productDto,
												@RequestPart(value = "image", required = false)MultipartFile image)throws IOException{
		
	    // 將從路徑中得到的 storeId 設定回 DTO 中
        // 這樣 Service 層才能夠正確地找到店家
        productDto.setStoresId(storeId);

        // 2. 呼叫 Service 層來執行新增邏輯
        Products savedProduct = productsService.addProduct(productDto, image);
        
        // 3. 將儲存好的 Entity 轉換回 DTO，再回傳給前端
        ProductsDto responseDto = productsService.convertToDto(savedProduct);

        // 4. 回傳 200 OK 以及新增成功的商品資料
        return ResponseEntity.ok(responseDto);
	}
	
	@PutMapping("/PUT/products/{id}") 
	@Operation(summary = "根據商品ID修改資料" ,description = "根據商品ID修改資料")
	@ApiResponse(responseCode = "200", description = "修改產品資料成功")
	public ResponseEntity<ProductsDto> editProdcutsPost(@PathVariable Integer id,//以實際ID為準，前端傳進來的ID不一定是實際ID
												@RequestPart("product") ProductsDto productDto,
												@RequestPart(value = "image", required = false) MultipartFile image
			) throws IOException {
		
        Products updatedProductEntity = productsService.editProductById(id, productDto, image);

        ProductsDto responseDto = productsService.convertToDto(updatedProductEntity); 

        return ResponseEntity.ok(responseDto);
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
