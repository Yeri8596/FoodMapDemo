package com.ispan.foodmap_final.dto.order;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;


@Getter                  
@AllArgsConstructor 	//自動產生有參數建構子

public class SalesPointDto {
	
    private LocalDate date; //當天日期
    
    private long orders;   	//當天訂單數量
    
    private BigDecimal revenue;  // 當天的營收總額


}
