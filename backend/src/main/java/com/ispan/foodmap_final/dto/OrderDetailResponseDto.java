package com.ispan.foodmap_final.dto;

import lombok.Data;

@Data
public class OrderDetailResponseDto {
	
	private Integer detailId;
	
	private Integer orderId;
	
	private Integer productId;
	
	private byte[] productImg;
	
	private Integer quantity;
	
	private Integer unitPrice;
	
}
