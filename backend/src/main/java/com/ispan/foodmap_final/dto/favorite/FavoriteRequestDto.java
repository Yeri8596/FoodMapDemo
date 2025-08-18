package com.ispan.foodmap_final.dto.favorite;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 接收前端輸入的收藏資料（用於新增/取消/切換收藏）
 *
 * <p>
 * 此類別用於 Controller 的請求參數接收，由 Spring MVC 將 JSON 轉成物件。
 * </p>
 *
 * @param memberId 會員 ID（必填）
 * @param storeId  店家 ID（必填）
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteRequestDto {
	private Integer memberId;

	private Integer storeId;
}
