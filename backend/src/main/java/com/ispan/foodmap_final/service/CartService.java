package com.ispan.foodmap_final.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ispan.foodmap_final.model.Carts;
import com.ispan.foodmap_final.repository.CartRepository;

@Service
public class CartService {

	@Autowired
	private CartRepository cartRepo;

	public List<Carts> showLoginUserCart(Integer userId) {
//		return cartRepo.findByMemberId(userId);
		return cartRepo.findByMembers_MemberId(userId);
	}
}
