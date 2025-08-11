package com.ispan.foodmap_final.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.ispan.foodmap_final.model.User;

public interface UserRepository extends JpaRepository<User, Integer> {

	User findByEmail(String email);

	User findById(User userId);
	
}
