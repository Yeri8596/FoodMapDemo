package com.ispan.foodmap_final.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ispan.foodmap_final.model.StoreCategory;


public interface StoreCategoryRepository extends JpaRepository<StoreCategory,Integer>{
	
	@Query(" SELECT s FROM Stores s WHERE s.storecategory.id = :categoryId")
	List <StoreCategory> searchStoresByCategory(@Param("categoryId") Integer categoryId);

}
