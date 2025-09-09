package com.ispan.foodmap_final.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.hashids.Hashids;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ispan.foodmap_final.controller.CartController;
import com.ispan.foodmap_final.controller.OrdersController;
import com.ispan.foodmap_final.dto.order.OrderDetailDto;
import com.ispan.foodmap_final.dto.order.OrderRequestDto;
import com.ispan.foodmap_final.dto.order.OrderResponseDto;
import com.ispan.foodmap_final.dto.order.OrderStatusUpdateDto;
import com.ispan.foodmap_final.model.Carts;
import com.ispan.foodmap_final.model.Members;
import com.ispan.foodmap_final.model.OrderDetails;
import com.ispan.foodmap_final.model.Orders;
import com.ispan.foodmap_final.model.Orders.orderStatus;
import com.ispan.foodmap_final.model.Products;
import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.repository.CartRepository;
import com.ispan.foodmap_final.repository.MemberRepository;
import com.ispan.foodmap_final.repository.OrdersRepositoy;
import com.ispan.foodmap_final.repository.ProductsRespository;
import com.ispan.foodmap_final.repository.StoresRepository;

@Service
public class OrderService {

	// 放商業邏輯，不對資料庫下指令(DAO)

	@Autowired
	private OrdersRepositoy orderRepo;

	@Autowired
	private CartRepository cartRepo;

	@Autowired
	private MemberRepository memberRepo;

	@Autowired
	private StoresRepository storeRepo;

	@Autowired
	private ProductsRespository productRepo;

	@Autowired
	private Hashids hashids;

	// 1. 新增訂單
	// 價格計算、庫存檢查、建立實體並儲存到資料庫
	// 說明：
	// 接收訂單所需的資訊（例如會員 ID、商品清單、收件地址、支付方式）。
	// 在後端進行所有價格計算和驗證，確保金額準確且安全。
	// 檢查商品庫存。
	// 建立 Orders 實體和相關聯的 OrderDetails 實體。
	// 將訂單儲存到資料庫中。
	// 可能還會觸發其他流程，如：清空購物車、發送訂單確認郵件或簡訊。

	// 待研究EcPay 綠界金流串接API
	// 回傳orderId
	@Transactional
	public String createOrder(OrderRequestDto orderDto) {

		// 1-1.驗證會員和店家是否存在

		if (orderDto.getMemberId() == null || orderDto.getStoreId() == null) {
			throw new IllegalArgumentException("會員ID或商店ID必填");
		}

		if (orderDto.getPickupTime() == null || orderDto.getPickupDate() == null) {
			throw new IllegalArgumentException("取餐時間ID必填");
		}

		if (orderDto.getOrderDetails() == null) {
			throw new IllegalArgumentException("商品ID與數量必填");
		}

		Optional<Members> opMember = memberRepo.findById(orderDto.getMemberId());
		Members member = new Members();
		if (opMember.isPresent()) {
			member = opMember.get();
		}

		Optional<Stores> opStore = storeRepo.findById(orderDto.getStoreId());
		Stores store = new Stores();
		if (opStore.isPresent()) {
			store = opStore.get();
		}

//		Orders newOrder = new Orders();
		Orders newOrder = new Orders();
		newOrder.setMembers(member);
		newOrder.setStores(store);
		newOrder.setOrderTime(orderDto.getOrderTime());
		newOrder.setPickupDate(orderDto.getPickupDate());
		newOrder.setPickupTime(orderDto.getPickupTime());
		newOrder.setOrderNotes(orderDto.getOrderNotes());
		newOrder.setStatus(Orders.orderStatus.Pending);

		;
		// 因為外來鍵關聯需要先儲存
//		orderRepo.save(newOrder);

		// 1-2. 計算訂單總金額
		Integer totalAmount = 0;
		List<OrderDetailDto> orderDetails = orderDto.getOrderDetails();

		if (newOrder.getOrderDetails() == null) {
			newOrder.setOrderDetails(new ArrayList<>());
		}

		for (OrderDetailDto item : orderDetails) {
			Products product = new Products();
			Optional<Products> opProducts = productRepo.findById(item.getProductId());

			if (opProducts.isPresent()) {
				product = opProducts.get();
			} else {
				throw new IllegalArgumentException("資料庫不存在ID:" + item.getProductId() + "商品");
			}

			// 檢查庫存(未來可優化)

			// 1-3.建立子表：orderDetail實體

			OrderDetails detail = new OrderDetails();

			detail.setProducts(product);
			detail.setQuantity(item.getQuantity());
			detail.setUnitPrice(product.getPrice());
			detail.setOrders(newOrder); // 關連到訂單 1 set 多(已儲存的order)

			// 將單一的 OrderDetail 物件加入到 Orders 的列表中
			newOrder.getOrderDetails().add(detail); // 多 set 1
			totalAmount += product.getPrice() * item.getQuantity();
			// 1-4. 設定最終總金額並儲存訂單
			newOrder.setOrderTotalAmount(totalAmount);
			// 扣商品庫存(通常在支付成功後進行，未來可優化)

		}
		// 刪除購物車項目

		List<Carts> carts = cartRepo.findByMemberAndStore(orderDto.getMemberId(), orderDto.getStoreId());
		for (Carts cart : carts) {
			cartRepo.deleteById(cart.getId());
		}

		Orders saveOrder = orderRepo.save(newOrder);

		return hashids.encode(saveOrder.getId());
	}
	// 2. 查詢訂單
	// 根據訂單 ID 查詢單一訂單。
	// 根據會員 ID 查詢該會員的所有訂單。
	// 根據訂單狀態（例如「待付款」、「已完成」）查詢訂單列表。
	// 支持分頁查詢，以處理大量資料。

	// 多條件查詢
	public Page<OrderResponseDto> findOrderCombined(Integer orderId, String storeNameLike, String productNameLike,
			Orders.orderStatus status, LocalDateTime startDate, LocalDateTime endDate, Integer page, Integer size) {

		System.out.println("內層service//////" + orderId);

		if (storeNameLike != null && storeNameLike.trim().isEmpty()) {
			storeNameLike = null;

		}
		;
		if (productNameLike != null && productNameLike.trim().isEmpty()) {
			productNameLike = null;
		}
		;
//		System.out.println("storeNameLike" + storeNameLike);
//		System.out.println("productNameLike" + productNameLike);
		// 創建 Pageable 物件
		// page: 頁碼 (從0開始), size: 每頁筆數
		Pageable pgb = PageRequest.of(page, size);

		Page<Orders> orders = orderRepo.findOrdersCombind(orderId, storeNameLike, productNameLike, status, startDate,
				endDate, pgb);
//		List<OrderResponseDto> collect = orders.stream().map(OrderResponseDto::new).collect(Collectors.toList());

		return orders.map(OrderResponseDto::new);
	}

	// 查詢所有訂單(admin) 已改成分頁格式
	public Page<OrderResponseDto> findAllOrder(Integer page, Integer size) {
		PageRequest pgb = PageRequest.of(page, size);

		Page<Orders> orders = orderRepo.findAll(pgb);

		return orders.map(OrderResponseDto::new);
	}

	// 查詢訂單by orderId
	public Optional<OrderResponseDto> findOrdersByOrderId(String hashId) {

		long[] decodeLongIds = hashids.decode(hashId);

		if (decodeLongIds.length > 0) {
			long originLongId = decodeLongIds[0];
			Integer orderId = (int) originLongId;

			Optional<Orders> opOrders = orderRepo.findById(orderId);

			return opOrders.map(OrderResponseDto::new);
		}
		// 5. 如果解碼失敗（陣列長度為0），直接回傳空的 Optional
		return Optional.empty();
	}

	// 查詢訂單by memberId
	public Page<OrderResponseDto> findOrdersByMemberId(Integer memberId, Integer page, Integer size) {

		Pageable pgb = PageRequest.of(page, size);

		Page<Orders> orders = orderRepo.findOrdersByMemberId(memberId, pgb);

//		List<OrderResponseDto> collect = orders.stream().map(OrderResponseDto::new).collect(Collectors.toList());
		return orders.map(OrderResponseDto::new);
	}

	// 查詢訂單by storeId
	public List<OrderResponseDto> findOrderByStoreId(Integer storeId) {
		List<Orders> orders = orderRepo.findOrdersByStoreId(storeId);
		List<OrderResponseDto> collect = orders.stream().map(OrderResponseDto::new).collect(Collectors.toList());
		return collect;
	}

	// 0827新增：商家查詢今天以前的歷史訂單
	public List<OrderResponseDto> findPastOrderByStoreId(Integer storeId) {

		LocalDate today = LocalDate.now();
		List<Orders> orders = orderRepo.findPastOrdersByStoreId(storeId, today);
		List<OrderResponseDto> collect = orders.stream().map(OrderResponseDto::new).collect(Collectors.toList());
		return collect;
	}

	// 0827新增：商家查詢今天的訂單
	public List<OrderResponseDto> findTodayOrderByStoreId(Integer storeId) {

		LocalDate today = LocalDate.now();
		List<Orders> orders = orderRepo.findTodayOrdersByStoreId(storeId, today);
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
	public List<OrderResponseDto> findOrderByIdOrStoreName(String hashId, String storeNameLike,
			String productNameLike) {

		long[] decodeLongIds = hashids.decode(hashId);
		Integer orderId = null;
		if (decodeLongIds.length > 0) {
			long originLongId = decodeLongIds[0];
			orderId = (int) originLongId;
		}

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

//	// 以最新訂單排序，每頁5筆
//	public List<Orders> findLatestOrders() {
//		PageRequest pgb = PageRequest.of(0, 5, Sort.Direction.DESC, "orderTime");
//
//		Page<Orders> page = orderRepo.findLatestOrder(pgb);
//
//		List<Orders> result = page.getContent();
//
//		return result;
//	}
//
//	// 訂單第X頁切換
//	public Page<Orders> findOrderByPage(Integer pageNumber) {
//		PageRequest pgb = PageRequest.of(pageNumber - 1, 10, Direction.DESC, "orderTime");
//
//		Page<Orders> page = orderRepo.findAll(pgb);
//
//		return page;
//	}

	// 3.更新訂單狀態
	@Transactional
	public Orders updateStatus(String hashId, OrderStatusUpdateDto updateDto) {

		long[] decodeLongIds = hashids.decode(hashId);
		Integer orderId = null;
		if (decodeLongIds.length > 0) {
			long originLongId = decodeLongIds[0];
			orderId = (int) originLongId;
		}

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

	public Orders markAsPaid(String hashId) {

		long[] decodeLongIds = hashids.decode(hashId);
		Integer orderId = null;
		if (decodeLongIds.length > 0) {
			long originLongId = decodeLongIds[0];
			orderId = (int) originLongId;
		}

		Optional<Orders> opOrder = orderRepo.findById(orderId);
		if (!opOrder.isPresent()) {
			throw new IllegalArgumentException("錯誤:輸入的訂單不得為空");
		}
		Orders orders = opOrder.get();
		orders.setStatus(Orders.orderStatus.Paid);
		return orderRepo.save(orders);
	}

	// 4. 取消訂單
	@Transactional
	public Orders cancelOrder(String hashId) {

		long[] decodeLongIds = hashids.decode(hashId);
		Integer orderId = null;
		if (decodeLongIds.length > 0) {
			long originLongId = decodeLongIds[0];
			orderId = (int) originLongId;
		}

		Optional<Orders> opOrder = orderRepo.findById(orderId);
		if (!opOrder.isPresent()) {
			throw new IllegalArgumentException("錯誤:輸入的訂單不得為空");
		}
		Orders orders = opOrder.get();
		orderStatus originStatus = orders.getStatus();

		if (originStatus == orderStatus.Pending) {
			orders.setStatus(Orders.orderStatus.Cancelled);
			return orderRepo.save(orders);
		} else {
			throw new IllegalStateException("訂單狀態已不可修改，請聯繫店家或是客服");
		}
	}

	// 5. 刪除訂單(軟刪除)
	@Transactional
	public Orders deleteOrdersById(String hashId) {

		long[] decodeLongIds = hashids.decode(hashId);
		Integer orderId = null;
		if (decodeLongIds.length > 0) {
			long originLongId = decodeLongIds[0];
			orderId = (int) originLongId;
		}

		Optional<Orders> op = orderRepo.findById(orderId);
		if (!op.isPresent()) {
			throw new IllegalArgumentException("錯誤:查無此訂單");
		}
		Orders order = op.get();
		order.setStatus(Orders.orderStatus.Cancelled);
		order.setActive(false);
		return orderRepo.save(order);

	}

// 6. 可考慮付款完成後寄送email通知

	// 查詢今日訂單 亭雅
	public List<OrderResponseDto> getTodayOrders(Integer storeId) {

		LocalDate today = LocalDate.now(ZoneId.of("Asia/Taipei")); // 換成你的時區
	    List<Orders> orders = orderRepo.findTodayOrders(storeId, today);
	    return orders.stream().map(OrderResponseDto::new).toList();
		
	}

	// 歷史訂單 亭雅
	public List<OrderResponseDto> getHistoryOrders(Integer storeId) {

		return orderRepo.findHistoryOrders(storeId);
	}

	// 查詢店家自有訂單 亭雅
	public List<OrderResponseDto> findStoreOrder(Integer storeId) {

		List<Orders> orders = orderRepo.findOrdersByStoreId(storeId);

		List<OrderResponseDto> collect = orders.stream().map(OrderResponseDto::new).collect(Collectors.toList());

		return collect;
	}

}
