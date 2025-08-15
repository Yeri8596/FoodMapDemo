package com.ispan.foodmap_final.restful;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.dto.CartRequestDto;
import com.ispan.foodmap_final.dto.CartResponseDto;
import com.ispan.foodmap_final.model.Carts;
import com.ispan.foodmap_final.service.CartService;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/cart")
public class CartRestController {

	@Autowired
	private CartService cartService;

	// 獲取當前登入會員的購物車
//	@GetMapping("path")
//	public ResponseEntity<List<Carts>> getCartByMemberId(@RequestParam String param) {
//		//從JWT token 或 session取得會員id,再查詢購物車
//	}

	// 查詢使用者的購物車
	@GetMapping("/members/{memberId}")
	public ResponseEntity<List<CartResponseDto>> findCartByMemberId(@PathVariable Integer memberId) {

		List<Carts> carts = cartService.showLoginUserCart(memberId);
		Integer totalAmount = cartService.calTotalAmount(memberId);

		List<CartResponseDto> cartDto = carts.stream().map(cart -> {
			CartResponseDto dto = new CartResponseDto();
			dto.setId(cart.getId());
			dto.setMemberId(memberId);
			dto.setStoreId(cart.getStores().getId());
			dto.setProductId(cart.getProducts().getId());
			dto.setUnitPrice(cart.getProducts().getPrice());
//			dto.setProductImg(cart.getProducts().getImage());
			dto.setQuantity(cart.getQuantity());
			dto.setSubtotal(totalAmount);

			return dto;
		}).collect(Collectors.toList());

		return ResponseEntity.ok(cartDto);
	}

	// 將商品新增至購物車or 更新購物車單一商品的數量
	@PostMapping("/{memberId}/add")
	public ResponseEntity<CartResponseDto> addToCart(@PathVariable Integer memberId,
			@RequestBody CartRequestDto cartDto) {

		// 若資料不存在回傳400 Bad Request
		if (memberId == null || cartDto.getProductId() == null) {
			return ResponseEntity.badRequest().build();
		}

		Carts cart = cartService.addToCart(memberId, cartDto.getProductId(), cartDto.getQuantity());
		Integer totalAmount = cartService.calTotalAmount(memberId);

		CartResponseDto dto = new CartResponseDto();
		dto.setId(cart.getId());
		dto.setMemberId(memberId);
		dto.setStoreId(cart.getStores().getId());
		dto.setProductId(cart.getProducts().getId());
		dto.setUnitPrice(cart.getProducts().getPrice());
//			dto.setProductImg(cart.getProducts().getImage());
		dto.setQuantity(cart.getQuantity());
		dto.setSubtotal(totalAmount);

		return ResponseEntity.ok(dto);
	}

	// 減少購物車的數量
	@PutMapping("/{memberId}/minus")
	public ResponseEntity<CartResponseDto> minusCartQty(@PathVariable Integer memberId,
			@RequestBody CartRequestDto cartDto) {

		if (cartDto.getMemberId() == null || cartDto.getProductId() == null) {
			return ResponseEntity.badRequest().build();
		}

		Carts cart = cartService.minusCartQty(cartDto.getMemberId(), cartDto.getProductId());
		Integer totalAmount = cartService.calTotalAmount(memberId);

		CartResponseDto dto = new CartResponseDto();
		dto.setId(cart.getId());
		dto.setMemberId(memberId);
		dto.setStoreId(cart.getStores().getId());
		dto.setProductId(cart.getProducts().getId());
		dto.setUnitPrice(cart.getProducts().getPrice());
//		dto.setProductImg(cart.getProducts().getImage());
		dto.setQuantity(cart.getQuantity());
		dto.setSubtotal(totalAmount);

		return ResponseEntity.ok(dto);
	}

	// 刪除購物車的單一品項
	@DeleteMapping("/products/{productId}")
	public ResponseEntity<Void> deleteCartItemByProduct(
			@PathVariable Integer productId,
			@RequestBody CartRequestDto cartDto) {

		try {
			// 成功刪除，回傳 204 No Content
			cartService.removeCartItem(cartDto.getMemberId(), productId);
			return ResponseEntity.noContent().build();
		} catch (Exception e) {
			// 找不到品項，回傳 404 Not Found
			return ResponseEntity.notFound().build();
		}

	}

}
