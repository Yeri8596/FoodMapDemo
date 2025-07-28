package com.ispan.foodmap_final.DDD.orderDetail;

import com.ispan.foodmap_final.DDD.order.Orders;
import com.ispan.foodmap_final.DDD.product.Products;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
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
	@Column(name="order_detail_id")
	private Integer id;
	
	@MapsId
	@JoinColumn(name="order_id")
	@OneToOne(fetch = FetchType.LAZY)
	private Orders orders;
	
	@JoinColumn(name= "product_id")
	@ManyToOne(fetch = FetchType.LAZY)
	private Products products;
	
	@Column(nullable = false, name="order_quantity")
	private Integer quantity;
	
	@Column(nullable = false, name="order_price")
	private Integer price;
}
