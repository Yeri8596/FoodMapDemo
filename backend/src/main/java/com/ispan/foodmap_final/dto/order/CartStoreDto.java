package com.ispan.foodmap_final.dto.order;

import java.util.List;

import lombok.Data;

@Data
public class CartStoreDto {
	
	private Integer storeId;
	
	private String storeName;
	
	private byte[] storePhoto;
	
	private Integer totalAmount;
	
	private List<CartItemDto> items;
}
