package com.ispan.foodmap_final.model;

import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "reviews")
public class Reviews {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer reviewId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "members_id", referencedColumnName = "member_id")
	@JsonIgnore
	private Members members;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "stores_id", referencedColumnName = "store_id")
	@JsonIgnore
	private Stores stores;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "order_id", referencedColumnName = "order_id")
	@JsonIgnore
	private Orders order;

	@Column(nullable = false)
	private Integer rating; // 評分 (1~5)

	@Column(length = 1000)
	private String content; // 評論文字

	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@Temporal(TemporalType.TIMESTAMP)
	private Date createdAt;

	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@Temporal(TemporalType.TIMESTAMP)
	private Date updatedAt;

	@Column(nullable = false)
	private Integer likesCount = 0; // 點讚數

	// 店家回覆內容
	@Column(name = "reply", length = 1000)
	private String reply;

	@Column(nullable = false)
	private Boolean isActive = true; // 是否有效 (軟刪除用)

	@PrePersist
	public void onCreate() {
		if (createdAt == null) {
			createdAt = new Date();
		}

		if (likesCount == null) {
			likesCount = 0;
		}

		if (isActive == null) {
			isActive = true;
		}
	}

	@PreUpdate
	public void onUpdate() {
		updatedAt = new Date(); // 每次更新都刷新
	}

}