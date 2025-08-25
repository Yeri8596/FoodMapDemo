package com.ispan.foodmap_final.dto.store;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummaryDto {
	
	private long orders;        // 今日訂單數
	
    private long pendingOrders;      // 待處理
    
    private long revenue;       // 今日營業額
    
    private double rating;        // 平均評價 (四捨五入到小數一位在 service 做)

}
