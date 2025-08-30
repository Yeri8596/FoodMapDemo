package com.ispan.foodmap_final.dto.order;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ispan.foodmap_final.model.Orders;


import lombok.Data;

@Data
public class OrderQueryDto {

	private String searchText; // 💡 新增這個通用搜尋欄位

	private String storeNameLike;

	private String productNameLike;

	private Orders.orderStatus status;
	
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime startDate;
    
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime endDate;
	
	private Integer page;
	
	private Integer size;
}
