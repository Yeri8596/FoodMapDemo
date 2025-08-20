package com.ispan.foodmap_final.dto.order;

import java.util.List;

import lombok.Data;

@Data
public class CartMemberDto {
	
	private Integer memberId;
	
	private String memberName;
	
	private String memberPhone;
	
	private List<CartStoreDto> storeCarts;
	
}
