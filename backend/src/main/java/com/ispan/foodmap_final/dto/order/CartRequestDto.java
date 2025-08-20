package com.ispan.foodmap_final.dto.order;


import lombok.Data;

@Data
public class CartRequestDto {
	
	private Integer memberId;
	
    private Integer productId;
    
    private Integer storeId;
    
    private Integer quantity;
	
}
