package com.ispan.foodmap_final.dto.review;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * API 統一回應格式
 *
 * <p>
 * 用來包裝所有 API 的回傳結果，包含狀態(success)、訊息(message)、以及真正的資料(data)。
 * </p>
 *
 * @param <T> 資料型別，例如 ReviewResponseDto、MemberReviewResponseDto
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
	private boolean success; // 是否成功
	private String message; // 提示訊息
	private T data; // 真正的資料內容

	// --- 工具方法 ---
	public static <T> ApiResponse<T> success(String message, T data) {
		return new ApiResponse<>(true, message, data);
	}

	public static <T> ApiResponse<T> fail(String message) {
		return new ApiResponse<>(false, message, null);
	}
}