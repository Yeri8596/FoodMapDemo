package com.ispan.foodmap_final.dto.product;

import lombok.Data;

@Data
public class ProductsDto {
	
	private Integer id;
	
	private String name;
	
	private String description;
	
	private Integer storesId;
	
	private String storesName;
	
	private Integer price;
	
	private Boolean available;
	
	private Integer productCategoryId;
	
	private String productCategoryName;
	
	private String imageUrl;
	
}
