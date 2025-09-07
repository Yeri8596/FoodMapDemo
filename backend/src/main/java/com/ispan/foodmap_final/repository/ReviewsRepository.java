package com.ispan.foodmap_final.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ispan.foodmap_final.model.Reviews;

public interface ReviewsRepository extends JpaRepository<Reviews, Integer> {
	// 查詢某會員的評論
	Page<Reviews> findByMembers_MemberIdAndIsActiveTrue(Integer memberId, Pageable pageable);

	// 查詢某會員的所有評論（包含已刪除與未刪除）
	Page<Reviews> findByMembers_MemberId(Integer memberId, Pageable pageable);

	// 查詢某店家的所有評論
	Page<Reviews> findByStores_IdAndIsActiveTrue(Integer storeId, Pageable pageable);

	// 查詢某店家的平均評分（只算有效的評論）
	@Query("SELECT AVG(r.rating) FROM Reviews r WHERE r.stores.id = :storeId AND r.isActive = true")
	Double findAverageRatingByStoreId(@Param("storeId") Integer storeId);

	// 計算該店有幾筆評分
	Integer countReviewsByStores_id(Integer storeId);

	// 可檢查同一張訂單是否已經被評論過
	boolean existsByOrder_Id(Integer orderId);

	// 評論數量（只算有效）
	@Query("SELECT COUNT(r) FROM Reviews r WHERE r.stores.id = :storeId AND r.isActive = true")
	Long countActiveReviewsByStoreId(@Param("storeId") Integer storeId);
}