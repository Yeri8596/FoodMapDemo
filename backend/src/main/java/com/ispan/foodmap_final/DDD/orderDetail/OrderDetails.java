package com.ispan.foodmap_final.DDD.orderDetail;

import com.ispan.foodmap_final.DDD.order.Orders;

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
	private Integer orderDetailId;
	
	@MapsId
	@JoinColumn(name="order_id")
	@OneToOne(fetch = FetchType.LAZY)
	private Orders orders;
	
//	@JoinColumn(name= "product_id")
//	@ManyToOne(fetch = FetchType.LAZY)
//	private Products products;
	
	@Column(nullable = false)
	private Integer orderDetailQuantity;
	
	@Column(nullable = false)
	private Integer orderPrice;
}
