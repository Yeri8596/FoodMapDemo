package com.ispan.foodmap_final.dto.favorite;

import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 回傳給前端的收藏資料
 *
 * <p>
 * 此類別用於 API 回應，避免直接暴露 Entity；欄位依前端常用資訊整理。
 * </p>
 *
 * @param success    操作是否成功（統一格式）
 * @param message    訊息（例如：新增成功/已取消/資料不存在）
 * @param favorited  目前狀態：true=已收藏 / false=未收藏（切換時最直覺）
 * @param favoriteId 收藏主鍵（未收藏時可為 null）
 * @param memberId   會員 ID
 * @param storeId    店家 ID
 * @param storeName  店家名稱
 * @param storeImage 店家圖片
 * @param createdAt  收藏建立時間（以指定格式輸出）
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteResponseDto {
	// 狀態欄位
	private boolean success;

	private String message;

	// 收藏欄位
	public boolean favorited;

	// 收藏本身資料
	private Integer favoriteId;

	private Integer memberId;

	private Integer storeId;

	private String storeName;

	private String storeAddress;

	private byte[] storeImage;

	private Double rating;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Taipei")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date createdAt;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Taipei")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date updatedAt;
}
