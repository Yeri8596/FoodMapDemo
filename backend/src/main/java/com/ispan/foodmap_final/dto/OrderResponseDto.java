package com.ispan.foodmap_final.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import com.ispan.foodmap_final.model.Members;
import com.ispan.foodmap_final.model.Orders;
import com.ispan.foodmap_final.model.Stores;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class OrderResponseDto {

	private Integer orderId;

	private Integer memberId;

	private Integer storeId;

	private LocalTime pickupTime;

	private LocalDate pickupDate;

	private LocalDateTime orderTime;

	private Integer orderTotalAmount;

	private String orderNotes;

	private Orders.orderStatus status;

	private List<OrderDetailDto> orderDetails;

	private boolean isActive = true;

	/**
	 * 這個建構子是為了讓 Service 層能從 Orders 實體映射資料到 DTO。 
	 * 這是無法用 Lombok 註解自動生成的，需要手動撰寫。
	 */
	public OrderResponseDto(Orders order) {
		this.orderId = order.getId();
		this.memberId = order.getMembers().getMemberId(); 
		this.storeId = order.getStores().getId(); 
		this.pickupTime = order.getPickupTime();
		this.pickupDate = order.getPickupDate();
		this.orderTime = order.getOrderTime();
		this.orderTotalAmount = order.getOrderTotalAmount();
		this.orderNotes = order.getOrderNotes();
		this.status = order.getStatus();
		this.isActive = order.isActive();
		// 如果有 OrderDetails，也應該在這裡進行映射
	}
}
