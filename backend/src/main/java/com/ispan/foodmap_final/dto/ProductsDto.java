package com.ispan.foodmap_final.dto;

import lombok.Data;

@Data
public class ProductsDto {
	
	private Integer id;
	
	private String name;
	
	private String description;
	
	private String stores;
	
	private Integer price;
	
	private Boolean available;
	
	private String category;
	
}
