package com.ispan.foodmap_final.dto.member;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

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

	// User 表的欄位
	private String email;

	private String userType;

	// Members 表的欄位
	private String name;

	private String phone;

	@JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Taipei")
	private Date birthday;

	private String gender;

	private String address;

	// 回傳給前端的時候，用 Base64 字串
	private String profilePicture;
}
