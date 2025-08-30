package com.ispan.foodmap_final.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.hashids.Hashids;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.dto.order.OrderDetailResponseDto;
import com.ispan.foodmap_final.dto.order.OrderQueryDto;
import com.ispan.foodmap_final.dto.order.OrderRequestDto;
import com.ispan.foodmap_final.dto.order.OrderResponseDto;
import com.ispan.foodmap_final.dto.order.OrderStatusUpdateDto;
import com.ispan.foodmap_final.model.OrderDetails;
import com.ispan.foodmap_final.model.Orders;
import com.ispan.foodmap_final.service.OrderDetailService;
import com.ispan.foodmap_final.service.OrderService;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/orders")
public class OrdersRestController {

	@Autowired
	private OrderService orderService;

	@Autowired
	private OrderDetailService detailService;

	@Autowired
	private Hashids hashids;

	// 查詢使用者的order
	@GetMapping("/members/{memberId}")
	public ResponseEntity<Page<OrderResponseDto>> getMemberOrder(@PathVariable Integer memberId,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {

		Page<OrderResponseDto> orderList = orderService.findOrdersByMemberId(memberId, page, size);

		return ResponseEntity.ok(orderList);
	}

	// 查詢店家的order
	@GetMapping("/stores/{storeId}")
	public ResponseEntity<List<OrderResponseDto>> getStoreOrder(@PathVariable Integer storeId) {

		return ResponseEntity.ok(orderService.findOrderByStoreId(storeId));
	}

	// 0827新增：查詢店家歷史的order(今天以前)
	@GetMapping("/store/past/{storeId}")
	public ResponseEntity<List<OrderResponseDto>> getStorePastOrder(@PathVariable Integer storeId) {

		return ResponseEntity.ok(orderService.findPastOrderByStoreId(storeId));
	}

	// 0827新增：查詢店家今天的order
	@GetMapping("/store/today/{storeId}")
	public ResponseEntity<List<OrderResponseDto>> getStoreTodayOrder(@PathVariable Integer storeId) {

		return ResponseEntity.ok(orderService.findTodayOrderByStoreId(storeId));
	}

	// 查詢所有的order(admin)
	@GetMapping("/admin/all-order")
	public ResponseEntity<Page<OrderResponseDto>> getAllOrder(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {
		// 建議導入分頁
		Page<OrderResponseDto> result = orderService.findAllOrder(page, size);

		return ResponseEntity.ok(result);
	}

	// 多層次查詢(admin)
	@PostMapping("/search/combined")
	// ResponseEntity<List<OrderResponseDto>>
	public ResponseEntity<Page<OrderResponseDto>> getOrders(@RequestBody OrderQueryDto dto) {

		Integer orderId = null;
		String storeNameLike = null;
		String productNameLike = null;

		if (dto.getSearchText() != null && !dto.getSearchText().trim().isEmpty()) {

			long[] decodeLongId = hashids.decode(dto.getSearchText().trim());

			if (decodeLongId.length > 0) {
				orderId = (int) decodeLongId[0];

			} else {
				storeNameLike = dto.getSearchText().trim();
				productNameLike = dto.getSearchText().trim();
			}
		}

		Page<OrderResponseDto> result = orderService.findOrderCombined(orderId, storeNameLike, productNameLike,
				dto.getStatus(), dto.getStartDate(), dto.getEndDate(), dto.getPage(), dto.getSize());

		System.out.println(result);

		return ResponseEntity.ok(result);
	}

	// 根據orderId查詢order
	@GetMapping("/{orderId}")
	public ResponseEntity<OrderResponseDto> getOrderById(@PathVariable String orderId) {

		Optional<OrderResponseDto> opOrders = orderService.findOrdersByOrderId(orderId);
		OrderResponseDto orders = new OrderResponseDto();
		if (opOrders.isPresent()) {
			orders = opOrders.get();
			return ResponseEntity.ok(orders);
		}
		// 沒找到回傳404 Not Found
		return ResponseEntity.notFound().build();
	}

	// 根據訂單狀態查詢order(admin)
	@GetMapping("/status/{status}")
	public ResponseEntity<List<OrderResponseDto>> getOrderByStatus(@PathVariable Orders.orderStatus status) {

		return ResponseEntity.ok(orderService.findOrderByState(status));
	}

	@GetMapping("/search")
	public ResponseEntity<List<OrderResponseDto>> getOrderByIdOrStoreName(
			@RequestParam(required = false) String orderId, @RequestParam(required = false) String storeNameLike,
			@RequestParam(required = false) String productNameLike) {

		List<OrderResponseDto> orders = orderService.findOrderByIdOrStoreName(orderId, storeNameLike, productNameLike);

		if (orders.isEmpty()) {
			return ResponseEntity.notFound().build();
		}

		return ResponseEntity.ok(orders);
	}

	@GetMapping("/search/date")
	public ResponseEntity<List<OrderResponseDto>> getOrderByDate(
			@RequestParam(required = false) LocalDateTime startDate,
			@RequestParam(required = false) LocalDateTime endDate) {
		List<OrderResponseDto> orders = orderService.findOrderByDate(startDate, endDate);
		return ResponseEntity.ok(orders);
	}

	// 根據orderId查詢orderdetail
//	@GetMapping("/details/{orderId}")
//	public ResponseEntity<List<OrderDetailResponseDto>> getOrderDetail(@PathVariable Integer orderId) {
//		List<OrderDetailResponseDto> details = detailService.findODByOrderId(orderId);
//		if (details.isEmpty()) {
//			return ResponseEntity.notFound().build();
//		}
//		return ResponseEntity.ok(details);
//	}

	// 新增訂單
	@PostMapping("/create")
	public ResponseEntity<String> createOrderWithOrderDetail(@RequestBody OrderRequestDto orderDto) {
		String orderId = orderService.createOrder(orderDto);
		return ResponseEntity.ok(orderId);
	}

	// 更新訂單狀態為paid(for 金流)
	@PutMapping("/{hashId}/mark-paid")
	public ResponseEntity<Orders> markOrderAsPaid(@PathVariable String hashId) {

		return ResponseEntity.ok(orderService.markAsPaid(hashId));
	}

	// 更新訂單狀態(其他)
	// 後台更新使用
	@PutMapping("/{orderId}/status")
	public ResponseEntity<Orders> updateOrderStatus(@PathVariable String orderId,
			@RequestBody OrderStatusUpdateDto updateDto) {

		return ResponseEntity.ok(orderService.updateStatus(orderId, updateDto));
	}

	// 取消訂單：只有在Pending才可取消，其他會報錯
	@PutMapping("/{orderId}/cancel")
	public ResponseEntity<Orders> cancelOrder(@PathVariable String orderId) {

		return ResponseEntity.ok(orderService.cancelOrder(orderId));
	}

	// 軟刪除訂單
	@DeleteMapping("/{orderId}")
	public ResponseEntity<Orders> deleteOrdersById(@PathVariable String orderId) {

		return ResponseEntity.ok(orderService.deleteOrdersById(orderId));
	}

}
