package com.ispan.foodmap_final.model;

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

@Entity
@Table(name = "products")
public class Products {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "product_id")
	private Integer id;

	@Column(name = "product_name")
	private String name;
	
	@JsonIgnore
	@ManyToOne
	@JoinColumn(name = "store_id")
	private Stores stores;

	@Column(name = " product_description")
	private String description;

	@Column(name = "product_price")
	private Integer price;

	@Lob
	@Column(name = "product_image")
	private byte[] image;// service或controller中記得做轉換 store_category_id

	@Column(name = " product_is_available")
	private Boolean available;
	
	@JsonIgnore
	@ManyToOne
	@JoinColumn(name = "product_category_id")
	private ProductCategory productCategory;

	// private ProductCategory category;
	
	@JsonIgnore
	@OneToMany(mappedBy = "products", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<OrderDetails> orderdetails;
	
	@JsonIgnore
	@OneToMany(mappedBy = "products", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private List<Carts> carts;

	public Products() {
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

	public Stores getStores() {
		return stores;
	}

	public void setStores(Stores stores) {
		this.stores = stores;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Integer getPrice() {
		return price;
	}

	public void setPrice(Integer price) {
		this.price = price;
	}

	public byte[] getImage() {
		return image;
	}

	public void setImage(byte[] image) {
		this.image = image;
	}

	public Boolean getAvailable() {
		return available;
	}

	public void setAvailable(Boolean available) {
		this.available = available;
	}

	
	public ProductCategory getProductCategory() {
		return productCategory;
	}

	public void setProductCategory(ProductCategory productCategory) {
		this.productCategory = productCategory;
	}

	public List<Carts> getCarts() {
		return carts;
	}

	public void setCarts(List<Carts> carts) {
		this.carts = carts;
	}

	public List<OrderDetails> getOrderdetails() {
		return orderdetails;
	}

	public void setOrderdetails(List<OrderDetails> orderdetails) {
		this.orderdetails = orderdetails;
	}

	public List<Carts> getCart() {
		return carts;
	}

	public void setCart(List<Carts> carts) {
		this.carts = carts;
	}

	@Override
	public String toString() {
		return "Products [id=" + id + ", name=" + name + ", stores=" + stores + ", description=" + description
				+ ", price=" + price + ", image=" + Arrays.toString(image) + ", available=" + available + ", productCategory="
				+ productCategory + ", orderdetails=" + orderdetails + ", carts=" + carts + "]";
	}

}