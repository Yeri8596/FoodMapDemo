package com.ispan.foodmap_final.restful;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.dto.OrderDetailResponseDto;
import com.ispan.foodmap_final.dto.OrderRequestDto;
import com.ispan.foodmap_final.dto.OrderResponseDto;
import com.ispan.foodmap_final.dto.OrderUpdateDto;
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

	// 查詢使用者的order
	@GetMapping("/members/{memberId}")
	public ResponseEntity<List<OrderResponseDto>> getMemberOrder(@PathVariable Integer memberId) {

		List<OrderResponseDto> orderList = orderService.findOrdersByMemberId(memberId);

		return ResponseEntity.ok(orderList);
	}

	// 查詢店家的order
	@GetMapping("/stores/{storeId}")
	public ResponseEntity<List<OrderResponseDto>> getStoreOrder(@PathVariable Integer storeId) {

		return ResponseEntity.ok(orderService.findOrderByStoreId(storeId));
	}

	// 查詢所有的order(admin)
	@GetMapping("/admin/all-order")
	public ResponseEntity<List<OrderResponseDto>> getAllOrder() {
		// 建議導入分頁
		return ResponseEntity.ok(orderService.findAllOrder());
	}

	// 根據orderId查詢order
	@GetMapping("/{orderId}")
	public ResponseEntity<OrderResponseDto> getOrderById(@PathVariable Integer orderId) {
		Optional<OrderResponseDto> opOrders = orderService.findOrdersByOrderId(orderId);
		OrderResponseDto orders = new OrderResponseDto();
		if (opOrders.isPresent()) {
			orders = opOrders.get();
			return ResponseEntity.ok(orders);
		}
		// 沒找到回傳404 Not Found
		return ResponseEntity.notFound().build();
	}

	// 根據orderId查詢orderdetail
	@GetMapping("/details/{orderId}")
	public ResponseEntity<List<OrderDetailResponseDto>> getOrderDetail(@PathVariable Integer orderId) {
		List<OrderDetailResponseDto> details = detailService.findODByOrderId(orderId);
		if (details.isEmpty()) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(details);
	}

	// 新增訂單
	@PostMapping("/")
	public ResponseEntity<Integer> createOrderWithOrderDetail(@RequestBody OrderRequestDto orderDto) {

		return ResponseEntity.ok(orderService.createOrder(orderDto));
	}

	// 更新訂單狀態為paid(for 金流)
	@PutMapping("/{orderId}/mark-paid")
	public ResponseEntity<Orders> markOrderAsPaid(@PathVariable Integer orderId) {

		return ResponseEntity.ok(orderService.markAsPaid(orderId));
	}

	// 更新訂單狀態(其他)
	// 後台更新使用
	@PutMapping("/{orderId}/status")
	public ResponseEntity<Orders> updateOrderStatus(@PathVariable Integer orderId,
			@RequestBody OrderUpdateDto orderDto) {

		return ResponseEntity.ok(orderService.updateStatus(orderId, orderDto.getStatus()));
	}

	// 取消訂單：只有在Pending才可取消，其他會報錯
	@PutMapping("/{orderId}/cancel")
	public ResponseEntity<Orders> cancelOrder(@PathVariable Integer orderId) {

		return ResponseEntity.ok(orderService.cancelOrder(orderId));
	}

	// 軟刪除訂單
	@DeleteMapping("/{orderId}")
	public ResponseEntity<Orders> deleteOrdersById(@PathVariable Integer orderId) {

		return ResponseEntity.ok(orderService.deleteOrdersById(orderId));
	}

}
