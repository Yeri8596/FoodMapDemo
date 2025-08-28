package com.ispan.foodmap_final.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.ispan.foodmap_final.model.Members;
import com.ispan.foodmap_final.model.User;

public interface MemberRepository extends JpaRepository<Members, Integer> {
	
	Members findByUsers_UserId(Integer userId);

    @Query("select m.memberId from Members m where m.users.userId = :userId")
    Integer findMemberIdByUserId(@Param("userId") Integer userId);
	
}
