package com.ispan.foodmap_final.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ispan.foodmap_final.model.Stores;

public interface StoresRepository extends JpaRepository<Stores,Integer>{
	
	//關鍵字查詢店家
	@Query("SELECT s FROM Stores s WHERE s.name LIKE %:keyword% OR s.description LIKE %:keyword% OR s.address LIKE %:keyword%")
	List <Stores> searchStoresByKeyword(@Param("keyword") String keyword);
	
	//查看類別底下有哪些店家
	@Query(" SELECT s FROM Stores s WHERE s.storeCategory.id = :categoryId ")
	List<Stores> searchStoreByCategory(@Param("categoryId") Integer categoryId);
	
	
	//同時查詢類別&關鍵字
	@Query("SELECT s FROM Stores s WHERE s.storeCategory.id = :categoryId AND( s.name LIKE %:keyword% OR s.description LIKE %:keyword% OR s.address LIKE %:keyword%)")
    List<Stores> searchByCategoryAndKeyword(@Param("categoryId") Integer categoryId, @Param("keyword") String keyword);
}
