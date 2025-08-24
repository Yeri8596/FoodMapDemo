package com.ispan.foodmap_final.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
	public ResponseEntity<ReviewResponseDto> createReview(@RequestBody ReviewRequestDto request) {
		// 1. 呼叫 Service 新增評論
		Reviews review = reviewService.addReview(request.getMemberId(), request.getStoreId(), request.getRating(),
				request.getContent());

		// 2. 建立回傳物件
		ReviewResponseDto response = new ReviewResponseDto();

		// 3. 判斷是否新增成功
		if (review != null) {
			response.setSuccess(true);
			response.setMessage("新增成功");
			response.setReviewId(review.getReviewId());
			response.setMemberId(review.getMembers().getMemberId());
			response.setStoreId(review.getStores().getId());
			response.setRating(review.getRating());
			response.setContent(review.getContent());
			response.setCreatedAt(review.getCreatedAt());
			response.setUpdatedAt(review.getUpdatedAt());

			// 4. 回傳 HTTP 200 OK
			return ResponseEntity.ok(response);
		} else {
			// 3-2. 失敗：設定回傳狀態
			response.setSuccess(false);
			response.setMessage("新增失敗，會員或店家不存在");

			// 5. 回傳 HTTP 400（Bad Request），並附帶 response 資料
			return ResponseEntity.badRequest().body(response);
		}
	}

	/**
	 * 查詢單筆留言
	 */
	@GetMapping("/{id}")
	public ResponseEntity<ReviewResponseDto> getReviewById(@PathVariable Integer id) {
		// 1. 呼叫 Service 查詢評論
		Optional<Reviews> reviewOpt = reviewService.findById(id);

		// 2. 建立回傳物件
		ReviewResponseDto response = new ReviewResponseDto();

		// 3. 判斷是否查詢成功
		if (reviewOpt.isPresent()) {
			// 3-1. 成功：設定回傳狀態
			Reviews review = reviewOpt.get();

			response.setSuccess(true);
			response.setMessage("查詢成功");
			response.setReviewId(review.getReviewId());
			response.setMemberId(review.getMembers().getMemberId());
			response.setStoreId(review.getStores().getId());
			response.setRating(review.getRating());
			response.setContent(review.getContent());
			response.setCreatedAt(review.getCreatedAt());
			response.setUpdatedAt(review.getUpdatedAt());

			// 4. 回傳 HTTP 200 OK
			return ResponseEntity.ok(response);
		} else {
			// 3-2. 失敗：設定回傳狀態
			response.setSuccess(false);
			response.setMessage("查無此留言");

			// 5. 回傳 HTTP 404 Not Found
			return ResponseEntity.status(404).body(response);
		}
	}

	/**
	 * 更新留言
	 */
	@PutMapping("/{id}")
	public ResponseEntity<ReviewResponseDto> updateReview(@PathVariable Integer id,
			@RequestBody ReviewRequestDto request) {
		// 1. 呼叫 Service 更新評論
		Optional<Reviews> updateReview = reviewService.updateReview(id, request.getRating(), request.getContent());

		// 2. 建立回傳物件
		ReviewResponseDto response = new ReviewResponseDto();

		// 3. 判斷是否更新成功
		if (updateReview.isPresent()) {
			// 3-1. 成功：設定回傳狀態
			Reviews review = updateReview.get();

			response.setSuccess(true);
			response.setMessage("更新成功");
			response.setReviewId(review.getReviewId());
			response.setMemberId(review.getMembers().getMemberId());
			response.setStoreId(review.getStores().getId());
			response.setRating(review.getRating());
			response.setContent(review.getContent());
			response.setCreatedAt(review.getCreatedAt());
			response.setUpdatedAt(review.getUpdatedAt());

			// 4. 回傳 HTTP 200 OK
			return ResponseEntity.ok(response);
		} else {
			// 3-2. 失敗：設定回傳狀態
			response.setSuccess(false);
			response.setMessage("更新失敗，留言不存在");
		}

		// 5. 回傳 HTTP 404 Not Found
		return ResponseEntity.status(404).body(response);
	}

	/**
	 * 刪除留言
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<ReviewResponseDto> deleteReview(@PathVariable Integer id) {
		// 1. 呼叫 Service 查詢評論
		Optional<Reviews> reviewOpt = reviewService.findById(id);

		// 2. 建立回傳物件
		ReviewResponseDto response = new ReviewResponseDto();

		// 3. 判斷評論是否存在
		if (reviewOpt.isPresent()) {
			// 3-1. 存在 → 呼叫 Service 刪除
			reviewService.deleteById(id);

			// 4. 設定成功狀態
			response.setSuccess(true);
			response.setMessage("刪除成功");

			// 5. 回傳 HTTP 200 OK
			return ResponseEntity.ok(response);
		} else {
			// 3-2. 不存在 → 設定失敗狀態
			response.setSuccess(false);
			response.setMessage("刪除失敗，留言不存在");
		}
		// 6. 回傳 HTTP 404 Not Found
		return ResponseEntity.status(404).body(response);
	}

	/**
	 * 查詢某會員的所有留言
	 */
	@GetMapping("member/{memberId}")
	public ResponseEntity<ReviewResponseDto> getReviewsByMember(@PathVariable Integer memberId) {
		// 1. 呼叫 Service 查詢會員所有評論
		List<Reviews> reviews = reviewService.findByMemberId(memberId);

		// 2. 建立回傳物件
		ReviewResponseDto response = new ReviewResponseDto();

		// 3. 判斷是否有留言
		if (!reviews.isEmpty()) {
			response.setSuccess(true);
			response.setMessage("查詢成功");
			response.setReviewList(reviews);
		} else {
			// 3-2. 沒有留言
			response.setSuccess(false);
			response.setMessage("該會員尚無留言");
		}
		// 4. 回傳 HTTP 200 OK
		return ResponseEntity.ok(response);
	}

	/**
	 * 查詢某店家的所有留言
	 */
	@GetMapping("store/{storeId}")
	public ResponseEntity<ReviewResponseDto> getReviewsByStore(@PathVariable Integer storeId) {
		// 1. 呼叫 Service 查詢店家所有評論
		List<Reviews> reviews = reviewService.findByStoreId(storeId);

		// 2. 建立回傳物件
		ReviewResponseDto response = new ReviewResponseDto();
		// 3. 判斷是否有留言
		if (!reviews.isEmpty()) {
			response.setSuccess(true);
			response.setMessage("查詢成功");
			response.setReviewList(reviews);
		} else {
			// 3-2. 沒有留言
			response.setSuccess(false);
			response.setMessage("該店家尚無留言");
		}
		// 4. 回傳 HTTP 200（空資料）
		return ResponseEntity.ok(response);
	}

}
