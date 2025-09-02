package com.ispan.foodmap_final.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ispan.foodmap_final.dto.order.CartItemDto;
import com.ispan.foodmap_final.dto.order.CartMemberDto;
import com.ispan.foodmap_final.dto.order.CartStoreDto;
import com.ispan.foodmap_final.dto.order.OrderRequestDto;
import com.ispan.foodmap_final.model.Carts;
import com.ispan.foodmap_final.model.Members;
import com.ispan.foodmap_final.model.Products;
import com.ispan.foodmap_final.model.Stores;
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

	public List<Carts> findCartByMemberAndStore(Integer memberId, Integer storeId) {
		return cartRepo.findByMemberAndStore(memberId, storeId);
	};

	public List<Carts> findCartByMemberAndProduct(Integer memberId, Integer productId) {
		List<Carts> cartList = cartRepo.findByMembersAndProducts(memberId, productId);
		if (!cartList.isEmpty()) {
			return cartList;
		} else {
			return null;
		}

	};

	public Carts findCartByCartId(Integer cartId) {
		return cartRepo.findById(cartId).get();
	};

	// 將商品新增至購物車
	@Transactional
	public Carts addToCart(Integer memberId, Integer productId, Integer quantity) {
		List<Carts> cartList = cartRepo.findByMembersAndProducts(memberId, productId);

		if (!cartList.isEmpty()) {
			Carts carts = cartList.get(0);
			carts.setQuantity(carts.getQuantity() + quantity);
			return carts;
		} else {
			// 若cart不存在，要new cart，等member/user的findbyid
			Members members = memberRepo.findById(memberId)
					.orElseThrow(() -> new NoSuchElementException("找不到會員ID:" + memberId));
			Products products = productRepo.findById(productId)
					.orElseThrow(() -> new NoSuchElementException("找不到商品ID:" + productId));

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
		List<Carts> cartList = cartRepo.findByMembersAndProducts(memberId, productId);

		if (!cartList.isEmpty()) {
			Carts carts = cartList.get(0);
			if (carts.getQuantity() == 1) {
				cartRepo.delete(carts);
			} else {
				carts.setQuantity(carts.getQuantity() - 1);
				return carts;
			}
		}
		return null;
	}

	@Transactional
	public Carts updateCartQty(Integer memberId, Integer productId, Integer quantity) {
		List<Carts> cartList = cartRepo.findByMembersAndProducts(memberId, productId);

		if (!cartList.isEmpty()) {
			Carts carts = cartList.get(0);
			carts.setQuantity(quantity);
			return carts;
		}

		return null;
	}

	// 移除購物車的單一品項
	public void removeCartItem(Integer memberId, Integer productId) {
		List<Carts> cartList = cartRepo.findByMembersAndProducts(memberId, productId);
		if (!cartList.isEmpty()) {
			Carts carts = cartList.get(0);
			cartRepo.delete(carts);
		}

	}

	// 移除該商店的所有商品
	public void removeCart(Integer memberId, Integer storeId) {
		List<Carts> cartList = cartRepo.findByMemberAndStore(memberId, storeId);
		if (!cartList.isEmpty()) {
			for (Carts cart : cartList) {
				cartRepo.delete(cart);
			}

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
		if (!carts.isEmpty()) {
			cartRepo.deleteAll(carts);
		}

	}

	public CartMemberDto convertToCartDto(Integer memberId, List<Carts> carts) {

//		List<Carts> carts = cartRepo.findByMemberId(memberId);
//
//		if (carts == null || carts.isEmpty()) {
//			return null;
//		}

		// 2. 將購物車資料根據商店分組
		CartMemberDto cartMemberDto = new CartMemberDto();
		cartMemberDto.setMemberId(memberId);

		Members member = new Members();
		Optional<Members> opMember = memberRepo.findById(memberId);
		if (opMember.isPresent()) {
			member = opMember.get();

		}
		// 等待member資料創立
		cartMemberDto.setMemberName("派大星");
		cartMemberDto.setMemberPhone("09123456789");

		// 新增空的store
		List<CartStoreDto> cartStores = new ArrayList<>();

		// 建立一個空的map放分組的結果
		// key是Stores, value是該商店的購物車商品
		Map<Stores, List<Carts>> cartsByStore = new HashMap<>();

		// 遍歷所有購物車的項目
		for (Carts item : carts) {
			Stores store = item.getStores();
			// 檢查map是否有該商店
			if (cartsByStore.containsKey(store)) {
				// 若有，就把該商品加入現有列表
				cartsByStore.get(store).add(item);
			} else {
				List<Carts> newList = new ArrayList<>();
				newList.add(item);

				cartsByStore.put(store, newList);
			}
		}

		// 3. 分組之後的map，將資料轉成DTO
		for (Map.Entry<Stores, List<Carts>> entry : cartsByStore.entrySet()) {
			// 取得key、value
			Stores store = entry.getKey();
			List<Carts> itemInStore = entry.getValue();

			// 處理item的細部資料
			List<CartItemDto> itemDtos = new ArrayList<>();
			int totalAmount = 0;
			int totalQty = 0;

			// 將entity的屬性轉到cartItemDto
			for (Carts item : itemInStore) {

				CartItemDto itemDto = new CartItemDto();
				itemDto.setCartId(item.getId());
				itemDto.setProductId(item.getProducts().getId());
				itemDto.setProductName(item.getProducts().getName());
				itemDto.setProductImg(item.getProducts().getImage());
				itemDto.setQuantity(item.getQuantity());
				itemDto.setUnitPrice(item.getPrice());

				// 存總價
				int subTotal = item.getQuantity() * item.getPrice();
				itemDto.setSubTotal(subTotal);
				totalAmount += subTotal;

				// item 存入CartItemDto
				itemDtos.add(itemDto);

				totalQty += item.getQuantity();

			}

			// 新增store + 裝入資料
			CartStoreDto storeCartDto = new CartStoreDto();
			storeCartDto.setStoreId(store.getId());
			storeCartDto.setStoreName(store.getName());
			storeCartDto.setStorePhoto(store.getPhoto());
			storeCartDto.setStoreAddress(store.getAddress());
			storeCartDto.setPhone(store.getPhone());
			// 將商品列表裝入cartStoreDto
			storeCartDto.setItems(itemDtos);
			storeCartDto.setTotalAmount(totalAmount);
			storeCartDto.setCartQty(totalQty);

			// 將整理好的store資料裝進StoreDto
			cartStores.add(storeCartDto);
		}
		// 將整理好的store資料裝進Memberto
		cartMemberDto.setStoreCarts(cartStores);
		return cartMemberDto;
	}

	// 方法重載
	public CartMemberDto convertToCartDto(Integer memberId, Carts cart) {
		List<Carts> carts = new ArrayList<>();
		carts.add(cart);

		return convertToCartDto(memberId, carts);
	}
}
