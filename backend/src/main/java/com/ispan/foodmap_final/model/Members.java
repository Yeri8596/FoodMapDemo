package com.ispan.foodmap_final.model;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "members")
public class Members {

	// 主鍵：會員編號
	@Id
	@Column(name = "member_id")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer memberId;

	// 一對一：對應 users 表，唯一且不可為空
	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "users_id", // FK 欄位
			referencedColumnName = "user_id", // 對應 User.userId
			nullable = false, // 一定要有對應的 user
			unique = true // 一個 user 只能對應一個 member
	)
	private User users;

	@Column(name = "member_phone", length = 20)
	private String phone;

	@Column(name = "member_address", length = 255)
	private String address;

	@Column(name = "member_name", nullable = false, length = 50)
	private String name;

	@JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Taipei")
	@Column(name = "member_birthday")
	private Date birthday;

	@Column(name = "member_gender", length = 10)
	private String gender;

	// 圖片存在 DB → 用 byte[]
	@Lob
	@Column(name = "member_profile_picture")
	private byte[] profilePicture;
}