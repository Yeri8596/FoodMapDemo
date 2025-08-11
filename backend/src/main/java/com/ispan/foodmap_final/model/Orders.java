package com.ispan.foodmap_final.model;

import java.time.LocalTime;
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

	@JoinColumn(name = "member_id", nullable = false)
	@ManyToOne(fetch = FetchType.LAZY)
	private Members members;

	@JoinColumn(name = "store_id", nullable = false)
	@ManyToOne(fetch = FetchType.LAZY)
	private Stores stores;

	@Column(name = "order_time", nullable = false)
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@Temporal(TemporalType.TIMESTAMP)
	private Date orderTime;
	
	@Column
	private Integer orderTotalAmount;

	@Column(name = "order_notes")
	private String orderNotes;
	
	@Column
	private String orderStatus;

	@Column(nullable = false)
	private Date pickupDate;

	@Column(nullable = false)
	private LocalTime pickupTime;

	@PrimaryKeyJoinColumn
	@OneToOne(mappedBy = "orders", fetch = FetchType.LAZY)
	private OrderDetails orderDetails;

	@PrePersist
	public void onCreate() {
		if (orderTime == null) {
			orderTime = new Date();
		}
	}
}
