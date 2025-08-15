package com.ispan.foodmap_final.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ispan.foodmap_final.model.ProductCategory;
import com.ispan.foodmap_final.repository.ProductCategoryRepository;

@Service
public class ProductCategoryService {
	
	@Autowired
	private ProductCategoryRepository productCategoryRepo;
	
	public ProductCategory saveProductCategory(ProductCategory productCategoryToSave) {
		return productCategoryRepo.save(productCategoryToSave);
	}

	
	public List<ProductCategory> findAllProductCategory(){
		return productCategoryRepo.findAll();
	}

	
	public Optional<ProductCategory> findCategoryById(Integer id){
		return productCategoryRepo.findById(id);
	}
	
	
	public ProductCategory addProductCategory(ProductCategory productCategoryFromUser) {
		
		ProductCategory productCategory=new ProductCategory();
		
		productCategory.setName(productCategoryFromUser.getName());
		productCategory.setProducts(productCategoryFromUser.getProducts());
		
		return productCategoryRepo.save(productCategoryFromUser);
	}
	
	
	public Optional<ProductCategory> editProductCategoryById(ProductCategory categoryFromUser,Integer id){
		
		Optional<ProductCategory> categoryOp = productCategoryRepo.findById(id);
		
		if(categoryOp.isPresent()) {
			ProductCategory categoryToDb = categoryOp.get();
			categoryToDb.setName(categoryFromUser.getName());
			categoryToDb.setProducts(categoryFromUser.getProducts());
			
			return categoryOp;
			
		}
	return null;
	}
	
	public void deleteCategoryById(Integer id) {
		productCategoryRepo.deleteById(id);
	}
}
