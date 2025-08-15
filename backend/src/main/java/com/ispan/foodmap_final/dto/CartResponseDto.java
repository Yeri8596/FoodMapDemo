package com.ispan.foodmap_final.dto;

import lombok.Data;

@Data
public class CartResponseDto {
	
	private Integer id;
	
	private Integer memberId;
	
	private Integer storeId;
	
	private Integer productId;
	
	private byte[] productImg;
	
	private Integer quantity;
	
	private Integer unitPrice;
	
	private Integer subtotal;
}
