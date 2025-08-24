package com.ispan.foodmap_final.service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.ispan.foodmap_final.dto.product.ProductsDto;
import com.ispan.foodmap_final.model.ProductCategory;
import com.ispan.foodmap_final.model.Products;
import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.repository.ProductCategoryRepository;
import com.ispan.foodmap_final.repository.ProductsRespository;
import com.ispan.foodmap_final.repository.StoresRepository;
import com.ispan.foodmap_final.utils.AuthUtils;

@Service
public class ProductsService {
	
	@Autowired 
	private ProductsRespository productsRepo;
	
	@Autowired
	private StoresRepository storesRepo;
	
	
	@Autowired
	private ProductCategoryRepository productCategoryRepo;
	
	public Products saveProducts(Products productsToSave) {
		return productsRepo.save(productsToSave);
	}
	
	
	public ProductsDto convertToDto(Products products) {
		
		ProductsDto dto = new ProductsDto();
		
		 dto.setId(products.getId());
		 dto.setName(products.getName());
		 dto.setDescription(products.getDescription());
		 dto.setStoresId(products.getStores().getId());
		 dto.setStoresName(products.getStores().getName());
		 dto.setPrice(products.getPrice());
		 dto.setAvailable(products.getAvailable());
		 dto.setProductCategoryId(products.getProductCategory().getId());
		 
		 if (products.getImage() != null) {
			 
		    dto.setImageUrl("http://localhost:8080/api/products/"+products.getId()+"/photo");
		        
		 } else{
			 
		        dto.setImageUrl(null);
		}
		 return dto;
	 }
	
	public Products addProduct(ProductsDto productsDto,MultipartFile image) {
		
		Integer storeId = AuthUtils.getCurrentStoreId();

		Stores stores = storesRepo.findById(storeId)
		.orElseThrow(() -> new RuntimeException("找不到指定的店家 ID"+ productsDto.getStoresId()));

		
		ProductCategory productCategory = productCategoryRepo.findById(productsDto.getProductCategoryId())
		.orElseThrow(() -> new RuntimeException("找不到指定的產品類別 ID"+ productsDto.getProductCategoryId()));
		
		Products products = new Products();
		
		products.setStores(stores);
		products.setName(productsDto.getName());
		products.setDescription(productsDto.getDescription());
		products.setPrice(productsDto.getPrice());
		products.setProductCategory(productCategory);
		products.setAvailable(productsDto.getAvailable());
		
		if (image != null && !image.isEmpty()) {
	        try {
				products.setImage(image.getBytes());
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		return productsRepo.save(products);
		
		
	}
	
	public List<ProductsDto> findProductsByStoreId(Integer categoryId, String keyword){ //找某個店家的所有商品
		
		Integer storeId = AuthUtils.getCurrentStoreId();

	    boolean hasCategory = (categoryId != null);
	    boolean hasKeyword = (keyword != null && !keyword.trim().isEmpty());

	    List<Products> result = productsRepo.searchInStore(
	    	storeId,
	        hasCategory ? categoryId : null,
	        hasKeyword ? keyword.trim() : null
	    );

        // 將查詢結果 (List<Products>) 轉換成 DTO 列表
        return result.stream()
                     .map(this::convertToDto)
                     .collect(Collectors.toList());
	}

	
	
	public Optional<Products> findProductsById(Integer id){
		
		return  productsRepo.findById(id);
		
	}
		
	public List<ProductsDto>  findAllProducts(Integer storeId,Integer categoryId, String keyword){	//找所有店家的所有商品	
		
		boolean hasCategory = (categoryId != null);
        // 確保 keyword 不是 null 也不是只包含空白的字串
        boolean hasKeyword = (keyword != null && !keyword.trim().isEmpty());
        
        List<Products> result;
        
        if (hasCategory && hasKeyword) {
            // 情況一：分類和關鍵字都有，呼叫組合查詢
            result = productsRepo.searchInStore(storeId,categoryId, keyword.trim());
        } else if (hasCategory) {
            // 情況二：只有分類
            result = productsRepo.searchProductsByCategory(categoryId);
        } else if (hasKeyword) {
            // 情況三：只有關鍵字
            result = productsRepo.searchProductByKeyword(keyword.trim());
        } else {
            // 情況四：沒有任何條件，查詢全部
            result = productsRepo.findAll();
        }

        // 將查詢結果 (List<Products>) 轉換成 DTO 列表
        return result.stream()
                     .map(this::convertToDto)
                     .collect(Collectors.toList());
	}
	
	public List<ProductsDto> searchProductsInStore(Integer storsId, Integer categoryId, String keyword) {
		Integer storeId = AuthUtils.getCurrentStoreId();
		
	    List<Products> products = productsRepo.searchInStore(storeId, categoryId, keyword);
	    
	    
	    
	    // 將查詢結果轉換成 DTO
	    return products.stream()
	                   .map(this::convertToDto) // 假設您有 convertToDto 方法
	                   .collect(Collectors.toList());
	}
	
	public Products editProductById(Integer id,ProductsDto productsDto,MultipartFile image) throws IOException{
		
		Integer storeId = AuthUtils.getCurrentStoreId();
		
		Products products = productsRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("找不到要更新的店家，ID: " + id));
		
		if (!products.getStores().getId().equals(storeId)) {
	        throw new SecurityException("找不到此頁面");
	    }
		
		Stores stores = storesRepo.findById(productsDto.getStoresId())
		.orElseThrow(() -> new RuntimeException("找不到指定的店家 ID"+ productsDto.getStoresId()));
		
		ProductCategory productCategory = productCategoryRepo.findById(productsDto.getProductCategoryId())
		.orElseThrow(() -> new RuntimeException("找不到指定的產品類別 ID"+ productsDto.getProductCategoryId()));
		

		
		products.setStores(stores);
		products.setName(productsDto.getName());
		products.setDescription(productsDto.getDescription());
		products.setPrice(productsDto.getPrice());
		products.setAvailable(productsDto.getAvailable());
		products.setProductCategory(productCategory);
			
		if (image != null && !image.isEmpty()) {
			products.setImage(image.getBytes());
			
		}
		
		return productsRepo.save(products);
	}
	
	public void deleteProductById(Integer id) { //軟刪除
		
		  Products product = productsRepo.findById(id)
			        .orElseThrow(() -> new RuntimeException("找不到要刪除的商品，ID: " + id));
		
		Integer storeId = AuthUtils.getCurrentStoreId();
		 if (!product.getStores().getId().equals(storeId)) {
		        throw new SecurityException("你無權刪除此商品！");
		    }
	    
		 	product.setIsDeleted(true);
		    product.setDeletedAt(LocalDateTime.now());
		    productsRepo.save(product);
	    
	}
	
	public List<ProductsDto> searchProductsByKeyword(String keyword){
		List<Products> products = productsRepo.searchProductByKeyword(keyword);
		return products.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
	
	}
	
	public List<ProductsDto> searchProductsByCategory(Integer categoryId){
		
		List<Products> products = productsRepo.searchProductsByCategory(categoryId);
			
		 return products.stream()
                    .map(this::convertToDto)
                    .collect(Collectors.toList());
		
	}
	
	public List<ProductsDto> findProducts(Integer categoryId, String keyword) {
	    List<Products> result;

	    boolean hasCategory = (categoryId != null);
	    boolean hasKeyword = (keyword != null && !keyword.trim().isEmpty());

	    if (hasCategory && hasKeyword) {
	        // 情況一：同時用分類和關鍵字查詢
	        result = productsRepo.searchByKeywordAndCategory(categoryId, keyword);
	    } else if (hasCategory) {
	        // 情況二：只用分類查詢
	        result = productsRepo.searchProductsByCategory(categoryId);
	    } else if (hasKeyword) {
	        // 情況三：只用關鍵字查詢
	        result = productsRepo.searchProductByKeyword(keyword);
	    } else {
	        // 情況四：沒有任何條件，查詢全部
	        result = productsRepo.findAll();
	    }

	    // 將查詢結果 (List<Products>) 轉換成 DTO 列表
	    return result.stream()
	                 .map(this::convertToDto)
	                 .collect(Collectors.toList());
	}
	
	
}
