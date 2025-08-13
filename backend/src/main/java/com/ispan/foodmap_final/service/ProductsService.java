package com.ispan.foodmap_final.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ispan.foodmap_final.model.ProductCategory;
import com.ispan.foodmap_final.model.Products;
import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.repository.ProductCategoryRepository;
import com.ispan.foodmap_final.repository.ProductsRespository;
import com.ispan.foodmap_final.repository.StoresRepository;

@Service
public class ProductsService {
	
	@Autowired 
	private ProductsRespository productsRepo;
	
	@Autowired
	private StoresRepository storesRepo;
	
	@Autowired
	private ProductCategoryRepository productCategoryRepo;
	
	@Autowired
	private ProductCategoryService productCategoryService;
	
	@Autowired
	private StoresService storesService;
	
	public Products saveProducts(Products productsToSave) {
		return productsRepo.save(productsToSave);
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
	
	public List<Products> findByStoreId(Integer storeId){
		
		Optional <Stores> stores = storesService.findStoresById(storeId);
		
		if(stores.isPresent()) {
			return productsRepo.searchProductByStore(storeId);
		}
		return null;
	}
	
	
	public Optional<Products> findProductsById(Integer id){
		
		return  productsRepo.findById(id);
		
	}
		
	public List<Products> findAllProducts(){
		return  productsRepo.findAll();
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
	
	public List<Products> searchProductsByKeyword(String keyword){
		return productsRepo.searchProductByKeyword(keyword);
	}
	
	public List<Products> searchProductsByCategory(Integer categoryId){
		
		Optional <ProductCategory> productCategory = productCategoryService.findCategoryById(categoryId);
		
		if(productCategory.isPresent()) {
			
			return productsRepo.searchProductsByCategory(categoryId);

		}
		return null;
	}
	
	
}
