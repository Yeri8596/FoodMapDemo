package com.ispan.foodmap_final.DDD.cart;


import com.ispan.foodmap_final.DDD.member.Members;
import com.ispan.foodmap_final.DDD.product.Products;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@Entity
@Table
public class Carts {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer cartId;
	
	@JoinColumn(name="member_id", nullable = false)
	@ManyToOne(fetch = FetchType.LAZY)
	private Members members;
	
//	@JoinColumn(name="store_id", nullable = false)
//	@ManyToOne(fetch = FetchType.LAZY)
//	private Stores stores;
//	
	@JoinColumn(name="product_id", nullable = false)
	@ManyToOne(fetch = FetchType.LAZY)
	private Products products;
	
	@Column(nullable = false)
	private Integer cartQuantity;
	
	@Column(nullable = false)
	private Integer cartPrice;
	
	
	
}
