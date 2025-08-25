package com.ispan.foodmap_final.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ispan.foodmap_final.model.Favorites;

public interface FavoritesRepository extends JpaRepository<Favorites, Integer> {
	// 會員的收藏清單（新→舊，只撈 isActive = true 的）
	List<Favorites> findAllByMembers_MemberIdAndIsActiveTrueOrderByCreatedAtDesc(Integer memberId);

	// 某店被哪些人收藏的清單（只撈 isActive = true 的）
	List<Favorites> findAllByStores_IdAndIsActiveTrueOrderByCreatedAtDesc(Integer storeId);

	// 是否已收藏（只撈 isActive = true）
	boolean existsByMembers_MemberIdAndStores_IdAndIsActiveTrue(Integer memberId, Integer storeId);

	// 取那一筆收藏（不管 isActive）
	Optional<Favorites> findByMembers_MemberIdAndStores_Id(Integer memberId, Integer storeId);

	// 店家被收藏數（只算 isActive = true 的）
	long countByStores_IdAndIsActiveTrue(Integer storeId);
}
