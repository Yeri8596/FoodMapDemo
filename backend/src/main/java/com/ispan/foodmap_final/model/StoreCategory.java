package com.ispan.foodmap_final.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Entity
@Data
@Table(name = "store_category")

public class StoreCategory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "store_category_id")
	private Integer id;

	@Column(name = "store_category_name") // 加上分類名稱
	private String name;
	
	@JsonIgnore
	@OneToMany(mappedBy = "storeCategory",cascade = { CascadeType.PERSIST, CascadeType.MERGE },fetch = FetchType.LAZY)
	private List<Stores> stores;

	
}



