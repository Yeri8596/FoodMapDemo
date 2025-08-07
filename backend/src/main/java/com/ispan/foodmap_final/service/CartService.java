package com.ispan.foodmap_final.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ispan.foodmap_final.model.Carts;
import com.ispan.foodmap_final.model.Members;
import com.ispan.foodmap_final.model.Products;
import com.ispan.foodmap_final.repository.CartRepository;
import com.ispan.foodmap_final.repository.MemberRepository;
import com.ispan.foodmap_final.repository.ProductsRespository;

@Service
public class CartService {

	@Autowired
	private CartRepository cartRepo;
	
	@Autowired
	private MemberRepository memberRepo;
	
	@Autowired
	private ProductsRespository productRepo;

	public List<Carts> showLoginUserCart(Integer memberId) {
		return cartRepo.findByMembers_MemberId(memberId);
	};
	
	@Transactional
	public Carts addToCart(Integer memberId, Integer productId) {
		Optional<Carts> cartOptional = cartRepo.findByMembersAndProducts(memberId, productId);
		if(cartOptional.isPresent()) {
			Carts carts = cartOptional.get();
			carts.setQuantity(carts.getQuantity()+1);
			return carts;
		}else {
			//若cart不存在，要new cart，等member/user的findbyid	
			Members members = memberRepo.findById(memberId).get();
			Products products = productRepo.findById(productId).get();
			
			Carts newCart = new Carts();
			newCart.setMembers(members);
			newCart.setProducts(products);
			newCart.setQuantity(1);
			return cartRepo.save(newCart);
		}
	}
	
	@Transactional
	public Carts minusCartQty(Integer memberId, Integer productId) {
		Optional<Carts> cartOptional = cartRepo.findByMembersAndProducts(memberId, productId);
		
		if(cartOptional.isPresent()) {
			Carts carts = cartOptional.get();
			if(carts.getQuantity() == 1) {
				cartRepo.delete(carts);
			}else {
				carts.setQuantity(carts.getQuantity()-1);
				return carts;
			}
		}
		return null;
	}
}
