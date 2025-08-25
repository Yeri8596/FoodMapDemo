package com.ispan.foodmap_final.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.dto.review.ApiResponse;
import com.ispan.foodmap_final.dto.review.MemberReviewResponseDto;
import com.ispan.foodmap_final.dto.review.ReviewRequestDto;
import com.ispan.foodmap_final.dto.review.ReviewResponseDto;
import com.ispan.foodmap_final.model.Reviews;
import com.ispan.foodmap_final.service.ReviewService;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

/**
 * 負責處理評論（Reviews）的 API 請求，包括新增、查詢、更新、刪除。
 */
@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

	@Autowired
	private ReviewService reviewService;

	/**
	 * 新增留言
	 */
	@PostMapping
	public ApiResponse<ReviewResponseDto> createReview(@RequestBody ReviewRequestDto request) {
		// 呼叫 Service 新增評論
		Reviews review = reviewService.addReview(request.getMemberId(), request.getStoreId(), request.getRating(),
				request.getContent());

		// 判斷是否新增成功
		if (review != null) {
			// 建立回傳物件
			ReviewResponseDto response = new ReviewResponseDto();

			response.setReviewId(review.getReviewId());
			response.setUserName(review.getMembers().getName());
			response.setRating(review.getRating());
			response.setContent(review.getContent());
			response.setCreatedAt(review.getCreatedAt());
			response.setLikesCount(review.getLikesCount());

			return ApiResponse.success("新增成功", response);
		} else {
			return ApiResponse.fail("新增失敗，會員或店家不存在");
		}
	}

	/**
	 * 查詢單筆留言
	 */
	@GetMapping("/{id}")
	public ApiResponse<ReviewResponseDto> getReviewById(@PathVariable Integer id) {
		Optional<Reviews> reviewOpt = reviewService.findById(id);

		if (reviewOpt.isPresent()) {
			Reviews review = reviewOpt.get();
			ReviewResponseDto response = new ReviewResponseDto();

			response.setReviewId(review.getReviewId());
			response.setUserName(review.getMembers().getName());
			response.setRating(review.getRating());
			response.setContent(review.getContent());
			response.setCreatedAt(review.getCreatedAt());
			response.setLikesCount(review.getLikesCount());

			return ApiResponse.success("查詢成功", response);
		} else {
			return ApiResponse.fail("查無此留言");
		}
	}

	/**
	 * 更新留言
	 */
	@PutMapping("/{id}")
	public ApiResponse<ReviewResponseDto> updateReview(@PathVariable Integer id,
			@RequestBody ReviewRequestDto request) {

		Optional<Reviews> updateReview = reviewService.updateReview(id, request.getRating(), request.getContent());

		if (updateReview.isPresent()) {
			Reviews review = updateReview.get();
			ReviewResponseDto response = new ReviewResponseDto();

			response.setReviewId(review.getReviewId());
			response.setUserName(review.getMembers().getName());
			response.setRating(review.getRating());
			response.setContent(review.getContent());
			response.setCreatedAt(review.getCreatedAt());
			response.setLikesCount(review.getLikesCount());

			return ApiResponse.success("更新成功", response);
		} else {
			return ApiResponse.fail("更新失敗，留言不存在");
		}
	}

	/**
	 * 刪除留言（軟刪除）
	 */
	@DeleteMapping("/{id}")
	public ApiResponse<Void> deleteReview(@PathVariable Integer id) {
		boolean deleted = reviewService.deleteById(id);

		if (deleted) {
			return ApiResponse.success("刪除成功", null);
		} else {
			return ApiResponse.fail("刪除失敗，留言不存在");
		}
	}

	/**
	 * 查詢某會員的所有留言（會員中心用，分頁）
	 *
	 * @param memberId 會員 ID
	 * @param page     第幾頁（從 0 開始）
	 * @param size     每頁幾筆
	 * @return Page<MemberReviewResponseDto>
	 */
	@GetMapping("/member/{memberId}")
	public Page<MemberReviewResponseDto> getReviewsByMember(@PathVariable Integer memberId,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size) {

		// 直接呼叫 Service，回傳 Page<MemberReviewResponseDto>
		return reviewService.findByMemberId(memberId, page, size);
	}

	/**
	 * 查詢某店家的所有留言（店家頁面用，分頁 + 排序）
	 *
	 * @param storeId 店家 ID
	 * @param page    第幾頁（從 0 開始）
	 * @param size    每頁幾筆
	 * @param sort    排序方式（hot/new/high/low）
	 * @return Page<ReviewResponseDto>
	 */
	@GetMapping("/store/{storeId}")
	public Page<ReviewResponseDto> getReviewsByStore(@PathVariable Integer storeId,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size,
			@RequestParam(defaultValue = "hot") String sort) {

		// 直接呼叫 Service，回傳 Page<ReviewResponseDto>
		return reviewService.findByStoreId(storeId, page, size, sort);
	}

	/**
	 * 查詢某店家的平均評分
	 *
	 * @param storeId 店家 ID
	 * @return 平均評分（小數點一位）
	 */
	@GetMapping("/store/{storeId}/average-rating")
	public ApiResponse<Double> getAverageRating(@PathVariable Integer storeId) {
		double avg = reviewService.getAverageRating(storeId);

		if (avg > 0) {
			return ApiResponse.success("查詢成功", avg);
		} else {
			return ApiResponse.fail("目前尚無評分");
		}
	}
}
