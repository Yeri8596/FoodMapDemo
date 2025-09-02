package com.ispan.foodmap_final.dto.member;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ispan.foodmap_final.model.Members;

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
	private boolean success;

	private String message;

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

	// 自訂邏輯的建構子（需要對 Members 欄位做轉換）
	public MemberResponseDto(Members member) {
		this.memberId = member.getMemberId();
		this.email = member.getUsers().getEmail();
		this.userType = member.getUsers().getUserType();
		this.name = member.getName();
		this.phone = member.getPhone();
		this.birthday = member.getBirthday();
		this.gender = member.getGender();
		this.address = member.getAddress();

		// 圖片轉成 base64（如果為 null 要避免 NPE）
		if (member.getProfilePicture() != null) {
			this.profilePicture = java.util.Base64.getEncoder().encodeToString(member.getProfilePicture());
		} else {
			this.profilePicture = null;
		}
	}

}
