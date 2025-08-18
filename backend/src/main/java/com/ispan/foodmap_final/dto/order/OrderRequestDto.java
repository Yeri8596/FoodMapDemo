package com.ispan.foodmap_final.dto.order;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;
import java.util.List;

import lombok.Data;

@Data
public class OrderRequestDto {
	
	private Integer memberId;
	
	private Integer storeId;
	
	private LocalTime pickupTime;
	
	private LocalDate pickupDate;
	
	private LocalDateTime orderTime;
	
	private String orderNotes;
	
	private List<OrderDetailDto> orderDetails;
	
}
