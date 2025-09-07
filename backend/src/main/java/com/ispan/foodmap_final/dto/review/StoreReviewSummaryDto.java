package com.ispan.foodmap_final.dto.review;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StoreReviewSummaryDto {
	private Double averageRating;

	private Long activeReviewCount;
}
