package com.ispan.foodmap_final.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ispan.foodmap_final.model.Products;

public interface ProductsRespository extends JpaRepository<Products, Integer> {

	// 關鍵字查找產品名稱或描述
	@Query("SELECT p FROM Products p WHERE p.name LIKE %:keyword% OR p.description LIKE %:keyword%")
	List<Products> searchProductByKeyword(@Param("keyword") String keyword);

	// 查看店家底下有哪些產品
	// 將List<ProductsDto> 替換成 List<Products>
	@Query("SELECT p FROM Products p " +
		       "WHERE p.stores.id = :storeId " +
		       "AND p.isDeleted = false " +
		       "AND p.available = true")
		List<Products> searchProductByStore(@Param("storeId") Integer storeId);

	// 查看類別底下有哪些商品
	@Query(" SELECT p FROM Products p WHERE p.productCategory.id = :categoryId ")
	List<Products> searchProductsByCategory(@Param("categoryId") Integer categoryId);

	// 同時查詢類別&關鍵字
	@Query("SELECT p FROM Products p WHERE p.productCategory.id = :categoryId AND( p.name LIKE %:keyword% OR p.description LIKE %:keyword%)")
	List<Products> searchByKeywordAndCategory(@Param("categoryId") Integer categoryId,
			@Param("keyword") String keyword);

	// 查詢店家底下的產品且同時查詢類別&關鍵字但不包含以下架及已刪除產品
	@Query("""
	        SELECT p
	        FROM Products p
	        WHERE p.isDeleted = false
	          AND COALESCE(p.available, false) = true
	          AND p.stores.id = :storeId
	          AND (:categoryId IS NULL OR p.productCategory.id = :categoryId)
	          AND (
	                :keyword IS NULL OR :keyword = '' OR
	                LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
	                LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
	              )
	    """)
	    List<Products> searchInStore(@Param("storeId") Integer storeId,
	                                 @Param("categoryId") Integer categoryId,
	                                 @Param("keyword") String keyword);

	// 查詢已下架但未刪除商品
	@Query("SELECT p FROM Products p WHERE p.available = false AND p.isDeleted = false " + "AND p.stores.id = :storeId "
			+ "AND (:categoryId IS NULL OR p.productCategory.id = :categoryId) "
			+ "AND (:keyword IS NULL OR :keyword = '' OR p.name LIKE %:keyword% OR p.description LIKE %:keyword%)")
	List<Products> findUnavailableProducts(@Param("storeId") Integer storeId, @Param("categoryId") Integer categoryId,
			@Param("keyword") String keyword);

	// 查詢已刪除商品
	@Query("SELECT p FROM Products p " + "WHERE p.isDeleted = true " + "AND p.stores.id = :storeId "
			+ "AND (:categoryId IS NULL OR p.productCategory.id = :categoryId) "
			+ "AND (:keyword IS NULL OR :keyword = '' OR p.name LIKE %:keyword% OR p.description LIKE %:keyword%)")
	List<Products> findDeletedProducts(@Param("storeId") Integer storeId, @Param("categoryId") Integer categoryId,
			@Param("keyword") String keyword);
}
