package com.ispan.foodmap_final.DDD.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ispan.foodmap_final.DDD.javabean.Carts;
import com.ispan.foodmap_final.DDD.repository.CartRepository;

@Service
public class CartService {
	
	@Autowired
	private CartRepository cartRepo;
	
	public List<Carts> showLoginUserCart(Integer userId){
		return cartRepo.findByMemberId(userId);
	}
}
