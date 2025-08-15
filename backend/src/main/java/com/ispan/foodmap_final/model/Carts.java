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
	@Column(name = "cart_id")
	private Integer id;
	
	@JsonIgnore
	@JoinColumn(name = "member_id", nullable = false)
	@ManyToOne(fetch = FetchType.LAZY)
	private Members members;
	
	@JsonIgnore
	@JoinColumn(name = "store_id", nullable = false)
	@ManyToOne(fetch = FetchType.LAZY)
	private Stores stores;
	
	@JsonIgnore
	@JoinColumn(name = "product_id", nullable = false)
	@ManyToOne(fetch = FetchType.LAZY)
	private Products products;

	@Column(nullable = false, name = "cart_quantity")
	private Integer quantity;

	@Column(nullable = false, name = "cart_price")
	private Integer price;

}
