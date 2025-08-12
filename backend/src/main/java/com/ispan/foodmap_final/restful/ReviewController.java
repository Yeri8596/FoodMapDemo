package com.ispan.foodmap_final.restful;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.dto.ReviewRequest;
import com.ispan.foodmap_final.dto.ReviewResponse;
import com.ispan.foodmap_final.model.Reviews;
import com.ispan.foodmap_final.service.ReviewService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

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
	public ResponseEntity<ReviewResponse> createReview(@RequestBody ReviewRequest request) {
		// 1. 呼叫 Service 新增評論
		Reviews review = reviewService.addReview(request.getMemberId(), request.getStoreId(), request.getRating(),
				request.getContent());
		// 2. 建立回傳物件
		ReviewResponse response = new ReviewResponse();

		// 3. 判斷是否新增成功
		if (review != null) {
			response.setSuccess(true);
			response.setMessage("新增成功");
			response.setReview(review);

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
	public ResponseEntity<ReviewResponse> getReviewById(@PathVariable Integer id) {
		// 1. 呼叫 Service 查詢評論
		Optional<Reviews> reviewOpt = reviewService.findById(id);

		// 2. 建立回傳物件
		ReviewResponse response = new ReviewResponse();
		// 3. 判斷是否查詢成功
		if (reviewOpt.isPresent()) {
			// 3-1. 成功：設定回傳狀態
			response.setSuccess(true);
			response.setMessage("查詢成功");
			response.setReview(reviewOpt.get());

			// 4. 回傳 HTTP 200 OK
			return ResponseEntity.ok(response);
		} else {
			// 3-2. 失敗：設定回傳狀態
			response.setSuccess(false);
			response.setMessage("查無此留言");

			// 5. 回傳 HTTP 404 Not Found
			return ResponseEntity.notFound().build();
		}
	}

}
