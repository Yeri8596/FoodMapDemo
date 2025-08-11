package com.ispan.foodmap_final.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ispan.foodmap_final.model.Favorites;
import com.ispan.foodmap_final.model.Members;
import com.ispan.foodmap_final.model.Stores;

public interface FavoritesRepository extends JpaRepository<Favorites, Integer> {
	List<Favorites> findByMembers_MemberId(Integer memberId);

	List<Favorites> findByStores_StoreId(Integer storeId);

	boolean existsByMembersAndStores(Members members, Stores stores);

	Optional<Favorites> findByMembersAndStores(Members members, Stores stores);

	long deleteByMembersAndStores(Members members, Stores stores);
}
