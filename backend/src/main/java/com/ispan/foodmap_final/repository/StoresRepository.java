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
	
	@Query("SELECT s.photo FROM Stores s WHERE s.id = :storeId")
	byte[] findPhotoBytesByStoreId(@Param("storeId") Long storeId);
}
