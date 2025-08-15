package com.ispan.foodmap_final.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table
public class OrderDetails { 
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="order_detail_id")
	private Integer id;
	
//	@MapsId
	@JsonIgnore
	@JoinColumn(name="order_id", nullable = false)
	@ManyToOne(fetch = FetchType.LAZY)
	private Orders orders;
	
	@JsonIgnore
	@JoinColumn(name= "product_id")
	@ManyToOne(fetch = FetchType.LAZY)
	private Products products;
	
	@Column(nullable = false, name="order_quantity")
	private Integer quantity;
	
	// 訂單新增的時候的商品價格
	@Column(nullable = false, name="order_price")
	private Integer unitPrice;
}
