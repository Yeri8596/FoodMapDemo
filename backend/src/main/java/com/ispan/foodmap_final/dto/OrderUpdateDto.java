package com.ispan.foodmap_final.dto;

import com.ispan.foodmap_final.model.Orders;

import lombok.Data;

@Data
public class OrderUpdateDto {
	
	private Integer orderId;
	
	private Orders.orderStatus status;
}
