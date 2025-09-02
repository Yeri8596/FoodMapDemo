package com.ispan.foodmap_final.dto.review;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 店家頁面 → 顯示該店評論
 *
 * <p>
 * 此類別用於 API 回應，包含評論的完整資訊，時間欄位會依指定格式輸出。
 * </p>
 *
 * @param reviewId   評論 ID（主鍵）
 * @param userName   會員名稱
 * @param rating     評分
 * @param content    評論內容
 * @param createdAt  建立時間（格式 yyyy-MM-dd HH:mm:ss）
 * @param likesCount 按讚數
 */
@Getter
@Setter
@NoArgsConstructor // 無參數建構子，方便 Controller 先 new 再 set
@AllArgsConstructor // 全參數建構子，方便一次建立完整物件
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ReviewResponseDto {

	private Integer reviewId;

	private String userName;

	private Integer rating;

	private String content;

	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Taipei")
	private Date createdAt;

	private Integer likesCount;

	private String reply;
}
