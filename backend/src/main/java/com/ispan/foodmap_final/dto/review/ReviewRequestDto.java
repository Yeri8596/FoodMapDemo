package com.ispan.foodmap_final.dto.review;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 接收前端傳入的評論資料（用於新增與更新評論）
 *
 * <p>
 * 此類別會用於 Controller 中的請求參數接收，由 Spring MVC 自動將 JSON 轉換成該物件。
 * </p>
 *
 * @param memberId 會員 ID（新增評論必填，更新通常不改）
 * @param storeId  店家 ID（新增評論必填，更新通常不改）
 * @param orderId  訂單 ID（必填，確保評論來源是完成的訂單）
 * @param rating   評分（新增必填，更新可選）
 * @param content  評論內容（可選）
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReviewRequestDto {
	private Integer memberId;

	private Integer storeId;

	private String orderId;

	@NotNull
	private Integer rating;

	@Size(max = 1000)
	private String content;

}
