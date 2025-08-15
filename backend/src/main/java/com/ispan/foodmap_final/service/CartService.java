package com.ispan.foodmap_final.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ispan.foodmap_final.dto.OrderRequestDto;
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

	// 查詢該會員的購物車
	public List<Carts> showLoginUserCart(Integer memberId) {
		return cartRepo.findByMemberId(memberId);
	};

	// 將商品新增至購物車
	@Transactional
	public Carts addToCart(Integer memberId, Integer productId, Integer quantity) {
		Optional<Carts> cartOptional = cartRepo.findByMembersAndProducts(memberId, productId);
		if (cartOptional.isPresent()) {
			Carts carts = cartOptional.get();
			carts.setQuantity(carts.getQuantity() + quantity);
			return carts;
		} else {
			// 若cart不存在，要new cart，等member/user的findbyid
			Members members = memberRepo.findById(memberId).get();
			Products products = productRepo.findById(productId).get();

			Carts newCart = new Carts();
			newCart.setMembers(members);
			newCart.setStores(products.getStores());
			newCart.setProducts(products);
			newCart.setPrice(products.getPrice());
			newCart.setQuantity(quantity);
			return cartRepo.save(newCart);
		}
	}

	// 減少購物車的商品數量
	@Transactional
	public Carts minusCartQty(Integer memberId, Integer productId) {
		Optional<Carts> cartOptional = cartRepo.findByMembersAndProducts(memberId, productId);

		if (cartOptional.isPresent()) {
			Carts carts = cartOptional.get();
			if (carts.getQuantity() == 1) {
				cartRepo.delete(carts);
			} else {
				carts.setQuantity(carts.getQuantity() - 1);
				return carts;
			}
		}
		return null;
	}
	
	// 移除購物車的單一品項
	public void removeCartItem(Integer memberId, Integer productId) {
		 Optional<Carts> cartOptional = cartRepo.findByMembersAndProducts(memberId, productId);
		if(cartOptional.isPresent()) {
			Carts carts = cartOptional.get();
			cartRepo.delete(carts);
		}
		
	}

	// 計算 購物車總金額
	public Integer calTotalAmount(Integer memberId) {
		List<Carts> cartItems = cartRepo.findByMemberId(memberId);

		Integer totalAmount = 0;

		for (Carts item : cartItems) {
			Integer productId = item.getProducts().getId();
			
			Optional<Products> opProduct = productRepo.findById(productId);

			if (opProduct.isPresent()) {
				Products product = opProduct.get();
				totalAmount += product.getPrice() * item.getQuantity();
			} else {
				return 0;
			}
		}
		return totalAmount;

	}
	// 清空購物車
	// 結帳成功的時候發生 for orderService
	@Transactional
	public void clearCart(Integer memberId) {
		List<Carts> carts = cartRepo.findByMemberId(memberId);
		if(!carts.isEmpty()) {
			cartRepo.deleteAll(carts);
		}
		
	}
}
