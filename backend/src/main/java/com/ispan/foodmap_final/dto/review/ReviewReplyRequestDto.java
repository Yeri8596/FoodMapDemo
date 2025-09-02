package com.ispan.foodmap_final.dto.review;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 店家回覆評論的請求 DTO
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReviewReplyRequestDto {
	private String reply;
}