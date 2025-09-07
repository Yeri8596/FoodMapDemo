package com.ispan.foodmap_final.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.dto.review.ApiResponse;
import com.ispan.foodmap_final.dto.review.MemberReviewResponseDto;
import com.ispan.foodmap_final.dto.review.PageResponse;
import com.ispan.foodmap_final.dto.review.ReviewReplyRequestDto;
import com.ispan.foodmap_final.dto.review.ReviewRequestDto;
import com.ispan.foodmap_final.dto.review.ReviewResponseDto;
import com.ispan.foodmap_final.dto.review.StoreReviewSummaryDto;
import com.ispan.foodmap_final.model.Reviews;
import com.ispan.foodmap_final.service.ReviewService;

import jakarta.servlet.http.HttpServletRequest;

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
		Reviews review = reviewService.addReview(request.getMemberId(), request.getStoreId(), request.getHashId(),
				request.getRating(), request.getContent());

		// 判斷是否新增成功
		if (review != null) {
			// 建立回傳物件
			ReviewResponseDto dto = reviewService.toDto(review);
			return ApiResponse.success("新增成功", dto);
		} else {
			return ApiResponse.fail("新增失敗，會員、店家或訂單不存在 / 訂單狀態不符");
		}
	}

	/**
	 * 查詢單筆留言
	 */
	@GetMapping("/{id}")
	public ApiResponse<ReviewResponseDto> getReviewById(@PathVariable Integer id) {
		Optional<Reviews> op = reviewService.findById(id);

		if (op.isPresent()) {
			Reviews review = op.get();
			ReviewResponseDto dto = reviewService.toDto(review);

			return ApiResponse.success("查詢成功", dto);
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

		Optional<Reviews> op = reviewService.updateReview(id, request.getRating(), request.getContent());

		if (op.isPresent()) {
			Reviews review = op.get();
			ReviewResponseDto dto = reviewService.toDto(review);

			return ApiResponse.success("更新成功", dto);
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
	public ApiResponse<PageResponse<MemberReviewResponseDto>> getReviewsByMember(@PathVariable Integer memberId,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size) {

		Page<MemberReviewResponseDto> reviewPage = reviewService.findByMemberId(memberId, page, size);

		PageResponse<MemberReviewResponseDto> dto = new PageResponse<>(reviewPage.getContent(), reviewPage.getNumber(),
				reviewPage.getSize(), reviewPage.getTotalElements(), reviewPage.getTotalPages());

		return ApiResponse.success("查詢成功", dto);
	}

	/**
	 * 查詢登入店家的所有評論（後台用，分頁 + 排序）
	 *
	 * @param page 第幾頁（從 0 開始）
	 * @param size 每頁幾筆
	 * @param sort 排序方式（hot/new/high/low）
	 * @return Page<ReviewResponseDto>
	 */
	@GetMapping("/store")
	public ApiResponse<PageResponse<ReviewResponseDto>> getMyStoreReviews(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "5") int size, @RequestParam(defaultValue = "hot") String sort,
			HttpServletRequest request) {

		Integer storeId = (Integer) request.getAttribute("storeId");
		Page<ReviewResponseDto> reviewPage = reviewService.findByStoreId(storeId, page, size, sort);

		PageResponse<ReviewResponseDto> dto = new PageResponse<>(reviewPage.getContent(), reviewPage.getNumber(),
				reviewPage.getSize(), reviewPage.getTotalElements(), reviewPage.getTotalPages());

		return ApiResponse.success("查詢成功", dto);
	}

	/**
	 * 查詢登入店家的平均評分（後台用）
	 *
	 * @return 平均評分（小數點一位）
	 */
	@GetMapping("/store/average-rating")
	public ApiResponse<Double> getMyStoreAverageRating(HttpServletRequest request) {
		Integer storeId = (Integer) request.getAttribute("storeId");
		double avg = reviewService.getAverageRating(storeId);

		if (avg > 0) {
			return ApiResponse.success("查詢成功", avg);
		} else {
			return ApiResponse.fail("目前尚無評分");
		}
	}

	/**
	 * 店家回覆評論
	 *
	 * @param reviewId 評論 ID
	 * @param body     包含 reply 字串
	 * @return ApiResponse<String>
	 */
	@PutMapping("/{reviewId}/reply")
	public ApiResponse<String> replyReview(@PathVariable Integer reviewId, @RequestBody ReviewReplyRequestDto request) {
		boolean success = reviewService.replyReview(reviewId, request.getReply());

		if (success) {
			return ApiResponse.success("回覆成功", request.getReply());
		} else {
			return ApiResponse.fail("回覆失敗，找不到評論");
		}
	}

	/**
	 * 查詢某店家的所有評論（前台用，分頁 + 排序）
	 */
	@GetMapping("/store/{storeId}")
	public ApiResponse<PageResponse<ReviewResponseDto>> getReviewsByStore(@PathVariable Integer storeId,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "5") int size,
			@RequestParam(defaultValue = "hot") String sort) {

		Page<ReviewResponseDto> reviewPage = reviewService.findByStoreId(storeId, page, size, sort);

		PageResponse<ReviewResponseDto> dto = new PageResponse<>(reviewPage.getContent(), reviewPage.getNumber(),
				reviewPage.getSize(), reviewPage.getTotalElements(), reviewPage.getTotalPages());

		return ApiResponse.success("查詢成功", dto);
	}

	/**
	 * 查詢某店家的平均評分（前台用）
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

	/**
	 * 查詢某店家：有效留言數 + 平均評分
	 */
	@GetMapping("/store/{storeId}/summary")
	public StoreReviewSummaryDto getStoreReviewSummary(@PathVariable Integer storeId) {
		return reviewService.getReviewSummaryByStore(storeId);
	}

}
