package com.ispan.foodmap_final.DDD.users;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "users")
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "user_id")
	private Integer userId;

	@Column(name = "user_email", unique = true, nullable = false)
	private String email;

	@Column(name = "user_password_hash", nullable = false)
	private String password;

	@Column(name = "user_type", nullable = false)
	private String userType;

//	public String getPassword() {
//		return null;
//	}
//	

}