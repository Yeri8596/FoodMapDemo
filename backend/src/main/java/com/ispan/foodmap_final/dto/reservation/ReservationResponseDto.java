package com.ispan.foodmap_final.dto.reservation;

import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 回傳給前端的訂位資料
 *
 * <p>
 * 此類別用於 API 的回應，將資料庫的 Reservation Entity 轉換成更乾淨的 DTO， 避免直接暴露 Entity。
 * </p>
 *
 * @param reservationId     訂位 ID（主鍵，自動生成）
 * @param memberId          會員 ID（外鍵）
 * @param storeId           店家 ID（外鍵）
 * @param reservationTime   訂位時間
 * @param reservationPeople 訂位人數
 * @param reservationNote   訂位備註（可選）
 * @param reservationStatus 訂位狀態（待確認 / 已訂位 / 取消訂位）
 * @param createdTime       建立時間（後端自動生成）
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReservationResponseDto {

	// 狀態欄位（統一格式）
	private boolean success;

	private String message;

	// 訂位本身的資料
	private Integer reservationId;

	private Integer memberId;

	private Integer storeId;

	private String storeName;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Taipei")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date reservationTime;

	private Integer reservationPeople;

	private String reservationNote;

	private String reservationStatus;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Taipei")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date createdTime;
}
