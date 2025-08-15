package com.ispan.foodmap_final.dto;


import lombok.Data;

@Data
public class CartRequestDto {
	
	private Integer memberId;
	
    private Integer productId;
    
    private Integer quantity;
	
}
