package com.ispan.foodmap_final.dto.member;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 回傳用會員資料
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MemberResponseDto {
	private Integer memberId;

	private String email;

	private String userType;
}
