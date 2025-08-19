package com.ispan.foodmap_final.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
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
	@OneToOne(fetch = FetchType.LAZY)
	private Integer phone;
	
	@Column(name = "member_address")
	@OneToOne(fetch = FetchType.LAZY)
	private String address;

}