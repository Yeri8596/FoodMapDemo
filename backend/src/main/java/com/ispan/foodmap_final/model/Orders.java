package com.ispan.foodmap_final.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PrimaryKeyJoinColumn;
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
@Table
public class Orders {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "order_id")
	private Integer id;
	
	@JsonIgnore
	@JoinColumn(name = "member_id", nullable = false)
	@ManyToOne(fetch = FetchType.LAZY)
	private Members members;
	
	@JsonIgnore 
	@JoinColumn(name = "store_id", nullable = false)
	@ManyToOne(fetch = FetchType.LAZY)
	private Stores stores;

	@Column(name = "order_time", nullable = false)
//	@Temporal(TemporalType.TIMESTAMP)
//	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Taipei")
	private LocalDateTime orderTime;

	@Column
	private Integer orderTotalAmount;

	@Column(name = "order_notes")
	private String orderNotes;

	@Column
	@Enumerated(EnumType.STRING)
	private orderStatus status;

	@Column(nullable = false)
	private LocalDate pickupDate;

	@Column(nullable = false)
	private LocalTime pickupTime;
	
	@JsonIgnore
	@OneToMany(mappedBy = "orders", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
	private List<OrderDetails> orderDetails = new ArrayList<>();;
	
	// 軟刪除使用
	@Column
	private boolean isActive = true;
	
	@Column
	private String adminNotes;

	@PrePersist
	public void onCreate() {
		if (orderTime == null) {
			ZoneId taipeiTime = ZoneId.of("Asia/Taipei");
	        orderTime = LocalDateTime.now(taipeiTime);
			// 有bug
		}
	}
	
	public enum orderStatus{
		Pending,
		Paid,
		StoreConfirmed,
		Completed,
		Cancelled
	}
}
