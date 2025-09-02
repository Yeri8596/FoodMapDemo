package com.ispan.foodmap_final.model;

import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;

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
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.persistence.Index;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "reservations", indexes = {
		// 建立一個索引（Index）在 members_id 欄位
		// 目的：加速透過會員 ID 查詢訂位紀錄的速度
		// 例如：SELECT * FROM reservations WHERE member_id = ?;
		@Index(name = "idx_res_member", columnList = "members_id"),

		// 建立一個索引在 stores_id 欄位
		// 目的：加速透過店家 ID 查詢訂位紀錄的速度
		// 例如：SELECT * FROM reservations WHERE store_id = ?;
		@Index(name = "idx_res_store", columnList = "stores_id"),

		// 建立一個索引在 reservationTime 欄位
		// 目的：加速依照訂位時間排序或篩選的查詢
		// 例如：SELECT * FROM reservations WHERE reservationTime BETWEEN ? AND ?;
		@Index(name = "idx_res_time", columnList = "reservation_time") })
public class Reservations {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer reservationId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "members_id", nullable = false, referencedColumnName = "member_id")
	private Members member;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "stores_id", nullable = false, referencedColumnName = "store_id")
	private Stores store;

	@NotNull
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Taipei")
	@Temporal(TemporalType.TIMESTAMP)
	@Column(nullable = false)
	private Date reservationTime;

	@NotNull
	@Min(1)
	@Column(nullable = false)
	private Integer reservationPeople;

	@Size(max = 255)
	private String reservationNote;

	@NotNull
	@Column(nullable = false, length = 20)
	private String reservationStatus;

	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Taipei")
	@Temporal(TemporalType.TIMESTAMP)
	@Column(nullable = false)
	private Date createdTime;

	@PrePersist
	public void onCreate() {
		if (createdTime == null) {
			createdTime = new Date();
		}
		if (reservationStatus == null) {
			reservationStatus = "待確認"; // 預設為待確認
		}
	}

}
