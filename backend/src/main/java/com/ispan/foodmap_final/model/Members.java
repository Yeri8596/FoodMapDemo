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

	@Id
	@Column(name = "member_id")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer memberId;

	@JoinColumn(name = "users_id")
	@OneToOne(fetch = FetchType.LAZY)
	private User users;
	
	@Column(name = "member_phone")
	private Integer phone;
	
	@Column(name = "member_address")
	private String address;

	@Column(name = "member_name", nullable = false, length = 50)
	private String name;

	@Column(name = "member_phone", length = 20)
	private String phone;

	@JsonFormat(pattern = "yyyy-MM-dd", timezone = "Asia/Taipei")
	@Column(name = "member_birthday")
	private Date birthday;

	@Column(name = "member_gender", length = 10)
	private String gender;

	@Column(name = "member_address", length = 255)
	private String address;

	// 圖片存在 DB → 用 byte[]
	@Lob
	@Column(name = "member_profile_picture")
	private byte[] profilePicture;
}