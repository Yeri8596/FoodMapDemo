package com.ispan.foodmap_final.DDD.storecategory;

import java.util.List;

import com.ispan.foodmap_final.DDD.stores.Stores;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "store_category")

public class StoreCategory {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "store_category_id")
	private Integer id;

	@Column(name = "store_category_name") // 加上分類名稱
	private String name;

	@OneToMany(mappedBy = "storecategory",cascade = { CascadeType.PERSIST, CascadeType.MERGE },fetch = FetchType.LAZY)
	private List<Stores> stores;

	public StoreCategory() {// 反射建立物件，把物件建立的主導權給hibernate
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public List<Stores> getStores() {
		return stores;
	}

	public void setStores(List<Stores> stores) {
		this.stores = stores;
	}

}



