package com.ispan.foodmap_final.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.dto.order.CartMemberDto;
import com.ispan.foodmap_final.dto.order.CartRequestDto;
import com.ispan.foodmap_final.model.Carts;
import com.ispan.foodmap_final.service.CartService;
import com.ispan.foodmap_final.service.ProductsService;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/cart")
public class CartController {

	@Autowired
	private CartService cartService;

	// 獲取當前登入會員的購物車
//	@GetMapping("path")
//	public ResponseEntity<List<Carts>> getCartByMemberId(@RequestParam String param) {
//		//從JWT token 或 session取得會員id,再查詢購物車
//	}

	// 查詢使用者的所有購物車
	@GetMapping("/members/{memberId}")
	public ResponseEntity<CartMemberDto> findCartByMemberId(@PathVariable Integer memberId) {

		List<Carts> carts = cartService.showLoginUserCart(memberId);
		CartMemberDto memberCartDto = cartService.convertToCartDto(memberId, carts);

		if (memberCartDto != null && memberCartDto.getStoreCarts() != null
				&& !memberCartDto.getStoreCarts().isEmpty()) {
			return ResponseEntity.ok(memberCartDto);
		} else {
			return ResponseEntity.noContent().build();
		}

	}

	// 查詢特定的購物車資料
	@GetMapping("/member/find")
	public ResponseEntity<CartMemberDto> findCartByMemberAndStore(@RequestParam("memberId") Integer memberId,
			@RequestParam("storeId") Integer storeId) {

		List<Carts> carts = cartService.findCartByMemberAndStore(memberId, storeId);

		CartMemberDto memberCartDto = cartService.convertToCartDto(memberId, carts);

		if (memberCartDto != null) {
			return ResponseEntity.ok(memberCartDto);
		} else {
			return ResponseEntity.notFound().build();
		}

	}

	// 只是要取得Cart的數量
	@GetMapping("/find/quantity")
	public ResponseEntity<Integer> findCartByMemberAndProduct(@RequestParam Integer memberId,
			@RequestParam Integer productId) {

		List<Carts> carts = cartService.findCartByMemberAndProduct(memberId, productId);

		if (carts == null || carts.isEmpty()) {
			return ResponseEntity.ok(null); // 找不到該購物車商品(正常)
		}

		Integer quantity = carts.get(0).getQuantity();

		if (quantity != null) {
			return ResponseEntity.ok(quantity);
		} else {
			return ResponseEntity.notFound().build();

		}
	};

	// 將商品新增至購物車or 更新購物車單一商品的數量
	@PostMapping("/add")
	public ResponseEntity<CartMemberDto> addToCart(
			@RequestBody CartRequestDto cartDto) {
		
		System.out.println(cartDto);
		
		// 若資料不存在回傳400 Bad Request
		if (cartDto.getMemberId() == null || cartDto.getProductId() == null) {
			return ResponseEntity.badRequest().build();
		}

		Carts updateCart = cartService.addToCart(cartDto.getMemberId(), cartDto.getProductId(), cartDto.getQuantity());
		List<Carts> carts = cartService.findCartByMemberAndStore(cartDto.getMemberId(), updateCart.getStores().getId());
		CartMemberDto memberCartDto = cartService.convertToCartDto(cartDto.getMemberId(), carts);
		// 有bug待解決
		return ResponseEntity.ok(memberCartDto);

	}

	// 減少購物車的數量
	@PutMapping("/minus")
	public ResponseEntity<CartMemberDto> minusCartQty(@RequestBody CartRequestDto cartDto) {

		if (cartDto.getMemberId() == null || cartDto.getProductId() == null) {
			return ResponseEntity.badRequest().build();
		}

		Carts updateCart = cartService.minusCartQty(cartDto.getMemberId(), cartDto.getProductId());

		List<Carts> carts = cartService.findCartByMemberAndStore(cartDto.getMemberId(), cartDto.getStoreId());
		CartMemberDto memberCartDto = cartService.convertToCartDto(cartDto.getMemberId(), carts);

		return ResponseEntity.ok(memberCartDto);
	}

	@PutMapping("/update")
	public ResponseEntity<CartMemberDto> updateCartQty(@RequestBody CartRequestDto cartDto) {

		if (cartDto.getMemberId() == null || cartDto.getProductId() == null) {
			return ResponseEntity.badRequest().build();
		}

		Carts updateCart = cartService.updateCartQty(cartDto.getMemberId(), cartDto.getProductId(),
				cartDto.getQuantity());

		List<Carts> carts = cartService.findCartByMemberAndStore(cartDto.getMemberId(), updateCart.getStores().getId());
		CartMemberDto memberCartDto = cartService.convertToCartDto(cartDto.getMemberId(), carts);

		return ResponseEntity.ok(memberCartDto);
	}

	// 刪除購物車的單一品項
	@DeleteMapping("/delete")
	public ResponseEntity<CartMemberDto> deleteCartItemByProduct(@RequestBody CartRequestDto cartDto) {
		try {
			// 成功刪除，回傳 204 No Content
			cartService.removeCartItem(cartDto.getMemberId(), cartDto.getProductId());
			

			List<Carts> carts = cartService.showLoginUserCart(cartDto.getMemberId());
			CartMemberDto memberCartDto = cartService.convertToCartDto(cartDto.getMemberId(), carts);

			// 成功刪除，回傳 204 No Content
			return ResponseEntity.ok(memberCartDto);
		} catch (Exception e) {
			// 找不到品項，回傳 404 Not Found
			return ResponseEntity.notFound().build();
		}

	}

	// 刪除整台購物車
	@DeleteMapping("/delete/store")
	public ResponseEntity<CartMemberDto> deleteCartItemByStoreId(@RequestBody CartRequestDto cartDto) {
		try {
			// X成功刪除，回傳 204 No Content
			cartService.removeCart(cartDto.getMemberId(), cartDto.getStoreId());

			List<Carts> carts = cartService.showLoginUserCart(cartDto.getMemberId());
			CartMemberDto memberCartDto = cartService.convertToCartDto(cartDto.getMemberId(), carts);

			return ResponseEntity.ok(memberCartDto);

		} catch (Exception e) {
			return ResponseEntity.notFound().build();
		}

//				return ResponseEntity.noContent().build();
//			
//		} catch (Exception e) {
//			// 找不到品項，回傳 404 Not Found
//			return ResponseEntity.notFound().build();
//		}

	}

}
