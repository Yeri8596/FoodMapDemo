package com.ispan.foodmap_final.dto.store;

import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class StoresDto {
	
	private Integer id;
	
	private String name;
	
	private String description;

	private String address;

	private String phone;
	
	@JsonFormat(pattern = "HH:mm")
	private LocalTime openingTime;
	
	@JsonFormat(pattern = "HH:mm")
	private LocalTime closingTime;
	
	private String dayOff;
	
	private Integer storeCategoryId;

	private String photoUrl;
	
	private Double rating;
	
	private Integer ratingCount;
	
	private boolean isFavorite;


}
