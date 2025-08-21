package com.ispan.foodmap_final.dto.order;

import com.ispan.foodmap_final.model.Orders;

import lombok.Data;

@Data
public class OrderStatusUpdateDto {
	
	private Orders.orderStatus status;
	
	private String adminNotes;
}
