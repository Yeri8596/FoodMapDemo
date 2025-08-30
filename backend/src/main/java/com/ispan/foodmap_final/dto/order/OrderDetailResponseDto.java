package com.ispan.foodmap_final.dto.order;

import lombok.Data;

@Data
public class OrderDetailResponseDto {
	
	private Integer detailId;
	
	private String orderId;
	
//	private String hashId;
	
	private String productName;
	
	private byte[] productImg;
	
	private Integer quantity;
	
	private Integer unitPrice;
	
}
