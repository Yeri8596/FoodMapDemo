package com.ispan.foodmap_final.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ispan.foodmap_final.dto.ProductsDto;
import com.ispan.foodmap_final.model.Products;

public interface ProductsRespository extends JpaRepository<Products,Integer>{
	
	//關鍵字查找產品名稱或描述
	@Query("SELECT p FROM Products p WHERE p.name LIKE %:keyword% OR p.description LIKE %:keyword%")
	List<Products> searchProductByKeyword(@Param("keyword") String keyword);
	
	//查看店家底下有哪些產品 
	@Query(" SELECT p FROM Products p WHERE p.stores.id = :storeId ")
	List<ProductsDto> searchProductByStore(@Param("storeId") Integer storeId);
	
	//查看類別底下有哪些商品
	@Query(" SELECT p FROM Products p WHERE p.productCategory.id = :categoryId ")
	List<Products> searchProductsByCategory(@Param("categoryId") Integer categoryId);
	
}
