package com.ispan.foodmap_final.model;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

//import com.ispan.foodmap_final.cart.Carts;
//import com.ispan.foodmap_final.orderDetail.OrderDetails;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@Data
@Table(name = "products")
public class Products {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "product_id")
	private Integer id;

	@Column(name = "product_name")
	private String name;
	
	@ManyToOne
	@JoinColumn(name = "store_id")
	private Stores stores;

	@Column(name = "product_description")
	private String description;

	@Column(name = "product_price")
	private Integer price;

	@Lob
	@Column(name = "product_image")
	private byte[] image;// service或controller中記得做轉換 store_category_id

	@Column(name = "product_is_available")
	private Boolean available;
	
	@Column(name = "is_deleted") //軟刪除
	private Boolean isDeleted = false;
	
	@Column(name = "deleted_at")
	private LocalDateTime deletedAt;
	
	@ManyToOne
	@JsonIgnore
	@JoinColumn(name = "product_category_id")
	private ProductCategory productCategory;
	
	@JsonIgnore
	@OneToMany(mappedBy = "products", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<OrderDetails> orderdetails;
	
	@JsonIgnore
	@OneToMany(mappedBy = "products", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<Carts> carts;

	
	@Override
	public String toString() {
		return "Products [id=" + id + ", name=" + name + ", stores=" + stores + ", description=" + description
				+ ", price=" + price + ", image=" + Arrays.toString(image) + ", available=" + available + ", productCategory="
				+ productCategory + ", orderdetails=" + orderdetails + ", carts=" + carts + "]";
	}

}