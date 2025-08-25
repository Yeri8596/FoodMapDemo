package com.ispan.foodmap_final.dto.store;

import java.time.LocalTime;
import lombok.Data;

@Data
public class StoresDto {
	
	private Integer id;
	
	private String name;
	
	private String description;

	private String address;

	private String phone;

	private LocalTime openingTime;

	private LocalTime closingTime;
	
	private String dayOff;
	
	private Integer storeCategoryId;

	private String photoUrl;


}
