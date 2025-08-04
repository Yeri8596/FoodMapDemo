package com.ispan.foodmap_final.model;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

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
@Table(name="stores")
public class Stores {
	
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="store_id")
	private Integer id;
	
//	@ManyToOne
//	@JoinColumn(name = "user_id")
//	private Users user;
	
	@Column(name="store_name")
	private String name;
	
	@Column(name="store_description")
	private String description;
	
	@Column(name="store_address")
	private String address;
	
	
	@Column(name="store_phone")
	private String phone;
	
	@Column(name="store_opening_time")
	private LocalTime openingTime;
	
	@Column(name="store_closing_time")
	private LocalTime closingTime;
	
	@Column(name="store_day_off")
	private String dayOff;
	
	@Column(name="latitude")
	private double latitude;
	
	@Column(name="longitude")
	private double longitude;
	
	@Lob
	@Column(name="store_photo")
	private byte[] photo;//service或controller中記得做轉換 store_category_id 
	
	@ManyToOne
	@JoinColumn(name="store_category_id")
	private StoreCategory storecategory;
	
//	@OneToMany(mappedBy = "stores", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
//    private List<Orders> orders;
//	
//	@OneToMany(mappedBy = "stores", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
//    private List<Reviews> reviews;
//	
//	@OneToMany(mappedBy = "stores", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
//    private List<Cart> cart;
	
	public Stores() {
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

//	public Users getUser() {
//		return user;
//	}
//
//	public void setUser(Users user) {
//		this.user = user;
//	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public LocalTime getOpeningTime() {
		return openingTime;
	}

	public void setOpeningTime(LocalTime openingTime) {
		this.openingTime = openingTime;
	}

	public LocalTime getClosingTime() {
		return closingTime;
	}

	public void setClosingTime(LocalTime closingTime) {
		this.closingTime = closingTime;
	}

	public String getDayOff() {
		return dayOff;
	}

	public void setDayOff(String dayOff) {
		this.dayOff = dayOff;
	}

	public double getLatitude() {
		return latitude;
	}

	public void setLatitude(double latitude) {
		this.latitude = latitude;
	}

	public double getLongitude() {
		return longitude;
	}

	public void setLongitude(double longitude) {
		this.longitude = longitude;
	}

	public byte[] getPhoto() {
		return photo;
	}

	public void setPhoto(byte[] photo) {
		this.photo = photo;
	}


	public StoreCategory getStorecategory() {
		return storecategory;
	}

	public void setStorecategory(StoreCategory storecategory) {
		this.storecategory = storecategory;
	}

<<<<<<< HEAD
=======
	@Override
	public String toString() {
		return "Stores [id=" + id + ", name=" + name + ", description=" + description + ", address=" + address
				+ ", phone=" + phone + ", openingTime=" + openingTime + ", closingTime=" + closingTime + ", dayOff="
				+ dayOff + ", latitude=" + latitude + ", longitude=" + longitude + ", photo=" + Arrays.toString(photo)
				+ ", storecategory=" + storecategory + "]";
	}

>>>>>>> origin/feature0726/store
//	public List<Orders> getOrders() {
//		return orders;
//	}
//
//	public void setOrders(List<Orders> orders) {
//		this.orders = orders;
//	}
//
//	public List<Reviews> getReviews() {
//		return reviews;
//	}
//
//	public void setReviews(List<Reviews> reviews) {
//		this.reviews = reviews;
//	}
//
//	public List<Cart> getCart() {
//		return cart;
//	}
//
//	public void setCart(List<Cart> cart) {
//		this.cart = cart;
//	}

<<<<<<< HEAD
=======
	
	
	
>>>>>>> origin/feature0726/store
}
