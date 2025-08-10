package com.ispan.foodmap_final.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ispan.foodmap_final.model.Products;

public interface ProductsRespository extends JpaRepository<Products,Integer>{

	@Query("SELECT p FROM Products p WHERE p.name LIKE %:keyword% OR p.description LIKE %:keyword%")
	List <Products> searchProductByKeyword(@Param("keyword") String keyword);
	
	
	@Query(" SELECT p FROM Products p WHERE p.stores.id = :storeId ")
	List <Products> searchProductByStore(@Param("storeId") Integer storeId);
	
}
