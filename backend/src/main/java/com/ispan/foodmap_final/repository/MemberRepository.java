package com.ispan.foodmap_final.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ispan.foodmap_final.model.Members;

public interface MemberRepository extends JpaRepository<Members, Integer> {
	
	Members findByUsers_UserId(Integer userId);

	Members findUSerIdByMemberId(Integer memberId);
	
}
