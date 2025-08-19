package com.ispan.foodmap_final.dto.member;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 修改會員資料（目前僅支援修改密碼）
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MemberUpdateRequestDto {
	private Integer memberId;

	@NotBlank(message = "密碼不能為空")
	private String password; // 明文密碼，會在後端加密處理
}
