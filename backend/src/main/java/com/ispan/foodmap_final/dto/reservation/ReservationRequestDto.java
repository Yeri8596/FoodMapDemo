package com.ispan.foodmap_final.dto.reservation;

import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 接收前端輸入的訂位資料（用於新增與更新訂位）
 *
 * <p>
 * 此類別用於 Controller 中的請求參數接收，由 Spring MVC 自動將 JSON 轉換成該物件。
 * </p>
 *
 * @param memberId          會員 ID（新增訂位必填；更新通常不改）
 * @param storeId           店家 ID（新增訂位必填；更新通常不改）
 * @param reservationTime   訂位時間（新增必填；更新可選）
 * @param reservationPeople 訂位人數（新增必填；更新可選）
 * @param reservationStatus 訂位狀態（待確認 / 已訂位 / 取消訂位）
 * @param reservationNote   備註內容（可選）
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReservationRequestDto {
	// 新增時必填，修改時可不填
	private Integer memberId;

	private Integer storeId;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Taipei")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date reservationTime;

	@Min(1)
	private Integer reservationPeople;

	private String reservationStatus;

	private String reservationNote;
}
