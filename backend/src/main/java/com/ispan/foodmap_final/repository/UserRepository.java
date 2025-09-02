package com.ispan.foodmap_final.repository;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ispan.foodmap_final.model.User;



public interface UserRepository extends JpaRepository<User, Integer> {

	Optional<User> findByEmail(String email);

	boolean existsByEmail(String email);
    // 檢查 email 是否存在（常用於註冊重複性檢查）

	Optional<User> findById(Integer userId);

	User findUserIdByEmail(String email);
	
	User findUserTypeByEmail(String email);
	
}
