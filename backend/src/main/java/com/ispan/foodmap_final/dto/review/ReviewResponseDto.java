package com.ispan.foodmap_final.dto.review;

import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.ispan.foodmap_final.model.Reviews;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 回傳給前端的評論資料
 *
 * <p>
 * 此類別用於 API 回應，包含評論的完整資訊，時間欄位會依指定格式輸出。
 * </p>
 *
 * @param reviewId  評論 ID（主鍵）
 * @param memberId  會員 ID（評論作者）
 * @param storeId   店家 ID（被評論的店家）
 * @param rating    評分
 * @param content   評論內容
 * @param createdAt 建立時間（格式 yyyy-MM-dd HH:mm:ss）
 * @param updatedAt 更新時間（格式 yyyy-MM-dd HH:mm:ss）
 */
@Getter
@Setter
@NoArgsConstructor // 無參數建構子，方便 Controller 先 new 再 set
@AllArgsConstructor // 全參數建構子，方便一次建立完整物件
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReviewResponseDto {

	// 狀態欄位
	private Boolean success;

	private String message;

	// 單筆留言的欄位
	private Integer reviewId;

	private Integer memberId;

	private Integer storeId;

	private Integer rating;

	private String content;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Taipei")
	private Date createdAt;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Taipei")
	private Date updatedAt;

	// 多筆留言用的欄位
	private List<Reviews> reviewList;
}
