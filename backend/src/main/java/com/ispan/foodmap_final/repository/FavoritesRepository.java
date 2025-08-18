package com.ispan.foodmap_final.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ispan.foodmap_final.model.Favorites;

public interface FavoritesRepository extends JpaRepository<Favorites, Integer> {
	// 會員的收藏清單（新→舊）
	List<Favorites> findAllByMembers_MemberIdOrderByCreatedAtDesc(Integer memberId);

	// 某店被哪些人收藏的清單
	List<Favorites> findAllByStores_IdOrderByCreatedAtDesc(Integer storeId);

	// 是否已收藏
	boolean existsByMembers_MemberIdAndStores_Id(Integer memberId, Integer storeId);

	// 取那一筆收藏
	Optional<Favorites> findByMembers_MemberIdAndStores_Id(Integer memberId, Integer storeId);

	// 取消收藏 → 回刪除筆數
	long deleteByMembers_MemberIdAndStores_Id(Integer memberId, Integer storeId);

	// 店家被收藏數（統計）
	long countByStores_Id(Integer storeId);
}
