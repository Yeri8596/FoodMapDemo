package com.ispan.foodmap_final.dto.order;

import com.ispan.foodmap_final.model.Carts;

import lombok.Data;

@Data
public class CartItemDto {
	
	private Integer cartId;
	
	private Integer productId;

	private String productName;

	private byte[] productImg;

	private Integer quantity;

	private Integer unitPrice;
	
	private Integer subTotal;
	

}
