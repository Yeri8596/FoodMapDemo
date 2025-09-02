package com.ispan.foodmap_final.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.hashids.Hashids;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;

import com.ispan.foodmap_final.dto.order.OrderDetailResponseDto;
import com.ispan.foodmap_final.dto.order.OrderResponseDto;
import com.ispan.foodmap_final.dto.order.OrderStatusUpdateDto;
import com.ispan.foodmap_final.model.Carts;
import com.ispan.foodmap_final.model.OrderDetails;
import com.ispan.foodmap_final.model.Orders;
import com.ispan.foodmap_final.model.Products;
import com.ispan.foodmap_final.model.User;
import com.ispan.foodmap_final.model.Orders.orderStatus;
import com.ispan.foodmap_final.repository.CartRepository;
import com.ispan.foodmap_final.repository.MemberRepository;
import com.ispan.foodmap_final.repository.OrderDetailsRepository;
import com.ispan.foodmap_final.repository.OrdersRepositoy;
import com.ispan.foodmap_final.repository.ProductsRespository;
import com.ispan.foodmap_final.repository.StoresRepository;
import com.ispan.foodmap_final.repository.UserRepository;

@Service
public abstract class AdminService {

	@Autowired
	private UserRepository userRepo;

	@Autowired
	private MemberRepository memberRepo;

	@Autowired
	private CartRepository cartRepo;

	@Autowired
	private OrderDetailsRepository odRepo;

	@Autowired
	private OrdersRepositoy orderRepo;

	@Autowired
	private StoresRepository storeRepo;

	@Autowired
	private ProductsRespository productRepo;
	
	@Autowired
	private Hashids hashids;

//	user email查詢用戶

	public User findUserByEmail(User userId, String email) {

		return userId;
	}

	public String findUsertypeByID(User userId, String userType) {

		return userType;
	}

//	order 訂單

	// 2. 查詢訂單
	// 根據訂單 ID 查詢單一訂單。
	// 根據會員 ID 查詢該會員的所有訂單。
	// 根據訂單狀態（例如「待付款」、「已完成」）查詢訂單列表。
	// 支持分頁查詢，以處理大量資料。

	// 多條件查詢
	public Page<OrderResponseDto> findOrderCombined(Integer orderId, String storeNameLike, String productNameLike,
			Orders.orderStatus status, LocalDateTime startDate, LocalDateTime endDate, Integer page, Integer size) {

		if (storeNameLike != null && storeNameLike.trim().isEmpty()) {
			storeNameLike = null;
		}
		;
		if (productNameLike != null && productNameLike.trim().isEmpty()) {
			productNameLike = null;
		}
		;

		// 創建 Pageable 物件
		// page: 頁碼 (從0開始), size: 每頁筆數
		Pageable pgb = PageRequest.of(page, size);

		Page<Orders> orders = orderRepo.findOrdersCombind(orderId, storeNameLike, productNameLike, status, startDate,
				endDate, pgb);
//		List<OrderResponseDto> collect = orders.stream().map(OrderResponseDto::new).collect(Collectors.toList());

		return orders.map(OrderResponseDto::new);
	}

	// 查詢所有訂單(admin)
	public List<OrderResponseDto> findAllOrder() {
		List<Orders> orders = orderRepo.findAll();
		List<OrderResponseDto> collect = orders.stream().map(OrderResponseDto::new).collect(Collectors.toList());
		return collect;
	}

	// 查詢訂單by orderId
	public Optional<OrderResponseDto> findOrdersByOrderId(Integer orderId) {
		Optional<Orders> opOrders = orderRepo.findById(orderId);

		return opOrders.map(OrderResponseDto::new);
	}

	// 查詢訂單by memberId
	public List<OrderResponseDto> findOrdersByMemberId(Integer memberId) {
		List<Orders> orders = orderRepo.findOrdersByMemberId(memberId);
		List<OrderResponseDto> collect = orders.stream().map(OrderResponseDto::new).collect(Collectors.toList());
		return collect;
	}

	// 查詢訂單by storeId
	public List<OrderResponseDto> findOrderByStoreId(Integer storeId) {
		List<Orders> orders = orderRepo.findOrdersByStoreId(storeId);
		List<OrderResponseDto> collect = orders.stream().map(OrderResponseDto::new).collect(Collectors.toList());
		return collect;
	}

	// 查詢訂單by storeName
	public List<Orders> findOrderByStoreName(String storeName) {
		return orderRepo.findOrdersByStoreName(storeName);
	}

	// 查詢訂單by state
	public List<OrderResponseDto> findOrderByState(Orders.orderStatus status) {
		List<Orders> orders = orderRepo.findOrdersByStatus(status);
		List<OrderResponseDto> collect = orders.stream().map(OrderResponseDto::new).collect(Collectors.toList());
		return collect;
	}

	// 查詢訂單by 相似產品名稱
	public List<Orders> findOrderByProductNameLike(String ProductName) {
		return orderRepo.findOrdersByProductNameLike(ProductName);
	}

	// 查詢訂單by orderId或店名(admin)
	public List<OrderResponseDto> findOrderByIdOrStoreName(Integer orderId, String storeNameLike,
			String productNameLike) {
		List<Orders> orders = orderRepo.findOrdersByIdOrStoreName(orderId, storeNameLike, productNameLike);
		List<OrderResponseDto> collect = orders.stream().map(OrderResponseDto::new).collect(Collectors.toList());
		return collect;
	}

	// 查詢訂單by 時間
	public List<OrderResponseDto> findOrderByDate(LocalDateTime startDate, LocalDateTime endDate) {
		List<Orders> orders = orderRepo.findByOrderTimeBetween(startDate, endDate);
		List<OrderResponseDto> collect = orders.stream().map(OrderResponseDto::new).collect(Collectors.toList());
		return collect;
	}

	// 以最新訂單排序，每頁5筆
	public List<Orders> findLatestOrders() {
		PageRequest pgb = PageRequest.of(0, 5, Sort.Direction.DESC, "orderTime");

		Page<Orders> page = orderRepo.findLatestOrder(pgb);

		List<Orders> result = page.getContent();

		return result;
	}

	// 訂單第X頁切換
	public Page<Orders> findOrderByPage(Integer pageNumber) {
		PageRequest pgb = PageRequest.of(pageNumber - 1, 10, Direction.DESC, "orderTime");

		Page<Orders> page = orderRepo.findAll(pgb);

		return page;
	}

	// 3.更新訂單狀態
	@Transactional
	public Orders updateStatus(Integer orderId, OrderStatusUpdateDto updateDto) {

		Optional<Orders> opOrder = orderRepo.findById(orderId);

		if (!opOrder.isPresent()) {
			throw new IllegalArgumentException("錯誤:輸入的訂單不得為空");
		}

		Orders orders = opOrder.get();
		orders.setStatus(updateDto.getStatus());
		orders.setAdminNotes(updateDto.getAdminNotes());
		return orderRepo.save(orders);
	}

	// 3.2 將訂單更新為Paid

	public Orders markAsPaid(Integer orderId) {
		Optional<Orders> opOrder = orderRepo.findById(orderId);
		if (!opOrder.isPresent()) {
			throw new IllegalArgumentException("錯誤:輸入的訂單不得為空");
		}
		Orders orders = opOrder.get();
		orders.setStatus(Orders.orderStatus.Paid);
		return orderRepo.save(orders);
	}

	// 5. 刪除訂單(軟刪除)
	@Transactional
	public Orders deleteOrdersById(Integer orderId) {

		Optional<Orders> op = orderRepo.findById(orderId);
		if (!op.isPresent()) {
			throw new IllegalArgumentException("錯誤:查無此訂單");
		}
		Orders order = op.get();
		order.setStatus(Orders.orderStatus.Cancelled);
		order.setActive(false);
		return orderRepo.save(order);

	}

//	orderDetail 訂單細節
	// 苔英0831：因OrderResponseDto會回傳每筆訂單跟訂單細節 ，AdminContoller亦無引用，故暫註解該Service，若需要該隻功能，可直接引用OrderService 
	// 查詢訂單內的明細
	public List<OrderDetailResponseDto> findODByOrderId(String hashId) {
		// 用orderid找od
		
		 long[] decodeLongIds = hashids.decode(hashId);
	        Integer orderId = null;
	        if (decodeLongIds.length > 0) {
	            long originLongId = decodeLongIds[0];
	            orderId = (int) originLongId;
	        }
		List<OrderDetails> detailList = odRepo.findODByOrderId(orderId);

		List<OrderDetailResponseDto> dtoList = new ArrayList<>();

		for (OrderDetails detail : detailList) {
			OrderDetailResponseDto dto = new OrderDetailResponseDto();
			dto.setDetailId(detail.getId());
			dto.setOrderId(hashids.encode(detail.getOrders().getId()));
//			dto.setProductId(detail.getProducts().getId());
			dto.setProductImg(detail.getProducts().getImage());
			dto.setUnitPrice(detail.getProducts().getPrice());
			dto.setQuantity(detail.getQuantity());
			dtoList.add(dto);
		}

		return dtoList;

	}

	// 查詢特定產品存在在哪些訂單 for 銷售(後台)
	public List<OrderDetails> findOdByProductId(Integer productId) {
		return odRepo.findODByProductId(productId);
	}

	// 查詢所有訂單中某項商品的銷售數量(也可用sql寫)
	public Integer getProductTotalSales(Integer productId) {
		Integer totalSales = 0;
		List<OrderDetails> od = odRepo.findODByProductId(productId);
		for (OrderDetails item : od) {
			totalSales += item.getQuantity();
		}
		return totalSales;
	}

//	cart 會員購物車 (僅查看)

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
	
//	

}
