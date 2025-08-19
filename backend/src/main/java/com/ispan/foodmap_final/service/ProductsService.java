package com.ispan.foodmap_final.service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ispan.foodmap_final.dto.ProductsDto;
import com.ispan.foodmap_final.model.Products;
import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.repository.ProductsRespository;
import com.ispan.foodmap_final.repository.StoresRepository;

@Service
public class ProductsService {
	
	@Autowired 
	private ProductsRespository productsRepo;
	
	@Autowired
	private StoresRepository storesRepo;
	
	@Autowired
	private StoresService storesService;
	
	public Products saveProducts(Products productsToSave) {
		return productsRepo.save(productsToSave);
	}
	
	
	private ProductsDto convertToDto(Products productsDto) {
		ProductsDto dto = new ProductsDto();
		 dto.setId(productsDto.getId());
		 dto.setName(productsDto.getName());
		 dto.setDescription(productsDto.getDescription());
		 dto.setStores(productsDto.getStores().getName());
		 dto.setPrice(productsDto.getPrice());
		 dto.setAvailable(productsDto.getAvailable());
		 dto.setCategory(productsDto.getProductCategory().getName());
		 return dto;
	 }
	
	public Products addProduct(Integer storeId,Products productsFromUsers) {
		
		Optional<Stores> optionalStore = storesRepo.findById(storeId);
        if (optionalStore.isPresent()) {
        	Products products = new Products();
            products.setStores(optionalStore.get());
        } else {
            throw new IllegalArgumentException("找不到此店家");
        }
		
		Products products = new Products();
		products.setStores(productsFromUsers.getStores());
		products.setName(productsFromUsers.getName());
		products.setDescription(productsFromUsers.getDescription());
		products.setPrice(productsFromUsers.getPrice());
		products.setImage(productsFromUsers.getImage());
		products.setAvailable(productsFromUsers.getAvailable());
		
		
		return productsRepo.save(products); 
		
	}
	
	public List<ProductsDto> findByStoreId(Integer storeId){
		
		Optional<Stores> storeOp = storesService.findStoresById(storeId);

	    if (storeOp.isPresent()) {
	        Stores store = storeOp.get();

	        // 取得該店家的產品清單（假設 entity 有 getProducts()）
	        List<Products> products = store.getProducts();

	        return products.stream()
	                       .map(this::convertToDto)
	                       .collect(Collectors.toList());
	    }

	    // 如果店家不存在，回傳空的 List
	    return Collections.emptyList();
	}
	
	
	
	public Optional<Products> findProductsById(Integer id){
		
		return  productsRepo.findById(id);
		
	}
		
	public List<ProductsDto>  findAllProducts(){
		List<Products> products = productsRepo.findAll();
		
		 return products.stream()
                   .map(this::convertToDto)
                   .collect(Collectors.toList());
	}
	
	public List<ProductsDto> searchProductsInStore(Integer storeId, Integer categoryId, String keyword) {
	    List<Products> products = productsRepo.searchInStore(storeId, categoryId, keyword);
	    
	    // 將查詢結果轉換成 DTO
	    return products.stream()
	                   .map(this::convertToDto) // 假設您有 convertToDto 方法
	                   .collect(Collectors.toList());
	}
	
	public Optional<Products> editProductById(Products productsFromUsers,Integer id){
		
		Optional<Products> productsOp = productsRepo.findById(id);
		
		if(productsOp.isPresent()) {
			Products productsToDb = productsOp.get();
			productsToDb.setStores(productsFromUsers.getStores());
			productsToDb.setName(productsFromUsers.getName());
			productsToDb.setDescription(productsFromUsers.getDescription());
			productsToDb.setPrice(productsFromUsers.getPrice());
			productsToDb.setImage(productsFromUsers.getImage());
			productsToDb.setAvailable(productsFromUsers.getAvailable());
			productsToDb.setProductCategory(productsFromUsers.getProductCategory());
			
			return productsOp;
		}
		return null;
	}
	
	public void deleteProductById(Integer id) {
		productsRepo.deleteById(id);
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
	
	
}
