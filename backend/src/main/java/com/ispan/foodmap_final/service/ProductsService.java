package com.ispan.foodmap_final.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;

import com.ispan.foodmap_final.model.Products;
import com.ispan.foodmap_final.repository.ProductsRespository;

@Service
public class ProductsService {
	
	@Autowired 
	private ProductsRespository productsRepo;
	
	public Products saveProducts(Products productsToSave) {
		return productsRepo.save(productsToSave);
	}
	
	public Products addProduct(Products productsFromUsers) {
		
		Products products = new Products();
		products.setStores(productsFromUsers.getStores());
		products.setName(productsFromUsers.getName());
		products.setDescription(productsFromUsers.getDescription());
		products.setPrice(productsFromUsers.getPrice());
		products.setImage(productsFromUsers.getImage());
		products.setAvailable(productsFromUsers.getAvailable());
		
		
		return productsRepo.save(products); 
		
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
	
	
	
}
