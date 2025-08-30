package com.ispan.foodmap_final.model;

import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
// 新增複合唯一鍵：同一 members_id + stores_id 僅能有一筆
@Table(name = "favorites", uniqueConstraints = @UniqueConstraint(name = "uk_favorites_member_store", columnNames = {
		"members_id", "stores_id" }))
public class Favorites {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer favoriteId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "members_id", referencedColumnName = "member_id")
	private Members members;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "stores_id", referencedColumnName = "store_id")
	private Stores stores;

	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@Temporal(TemporalType.TIMESTAMP)
	private Date createdAt;

	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@Temporal(TemporalType.TIMESTAMP)
	private Date updatedAt;

	// 軟刪除用
	@Column(name = "is_active", nullable = false)
	private Boolean isActive = true;

	@PrePersist
	public void onCreate() {
		if (createdAt == null) {
			createdAt = new Date();
		}
	}

}
