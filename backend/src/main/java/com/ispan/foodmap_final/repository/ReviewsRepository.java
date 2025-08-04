package com.ispan.foodmap_final.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ispan.foodmap_final.model.Reviews;

public interface ReviewsRepository extends JpaRepository<Reviews, Integer> {
	List<Reviews> findByMember_MemberId(Integer memberId);
	List<Reviews> findByStore_StoreId(Integer storeId);
}
