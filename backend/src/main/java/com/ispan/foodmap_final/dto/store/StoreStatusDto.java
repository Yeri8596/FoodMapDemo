package com.ispan.foodmap_final.dto.store;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StoreStatusDto {
	
	 public boolean open;       // 有效營業：Approved && openStatus==true
	 
	 public boolean published;  // 是否已審核通過
	

}
