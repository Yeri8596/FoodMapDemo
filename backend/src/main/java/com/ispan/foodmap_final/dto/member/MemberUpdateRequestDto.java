package com.ispan.foodmap_final.dto.member;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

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

	// 修改密碼時需要舊密碼
    @NotBlank(message = "舊密碼不能為空")
    private String oldPassword;
	
	// 修改密碼時使用
	@NotBlank(message = "新密碼不能為空")
	private String password; // 明文密碼，會在後端加密處理

	// 修改會員個人資訊
	private String name;

	private String phone;

	@JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Taipei")
	private Date birthday;

	private String gender;

	private String address;

	// 前端傳來的圖片是 Base64 字串，所以這裡用 String
	// 後端再轉成 byte[] 存 DB
	private String profilePicture;
}
