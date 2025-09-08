package com.ispan.foodmap_final.model;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;


import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Entity
@Table(name = "stores")
public class Stores {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "store_id")
	private Integer id;

	@OneToOne
	@JoinColumn(name = "user_id")
	private User user;

	@Column(name = "store_name")
	private String name;

	@Column(name = "store_description")
	private String description;

	@Column(name = "store_address")
	private String address;

	@Column(name = "store_phone")
	private String phone;

	@Column(name = "store_opening_time")
	private LocalTime openingTime;

	@Column(name = "store_closing_time")
	private LocalTime closingTime;

	@Column(name = "store_day_off")
	private String dayOff;

	@Column(name = "latitude")
	private Double latitude;

	@Column(name = "longitude")
	private Double longitude;
	
	@Column(name = "open_status", nullable = false)
	private Boolean openStatus = false; //預設關閉
	
	@Column(name = "nearby_campus", nullable = true, length = 100)
	private String nearbyCampus;

	@Enumerated(EnumType.STRING)  // 存文字 PENDING/APPROVED/REJECTED
	@Column(name = "approval_status", nullable = false, length = 20)
	private ApprovalStatus approvalStatus = ApprovalStatus.Pending;

	@Lob
	@Column(name = "store_photo")
	private byte[] photo;// service或controller中記得做轉換 store_category_id
	
	@ManyToOne
	@JoinColumn(name = "store_category_id")
	private StoreCategory storeCategory;

	@OneToMany(mappedBy = "stores", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Orders> orders;
	
	@OneToMany(mappedBy = "stores", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Reviews> reviews;
	
	@OneToMany(mappedBy = "stores", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Carts> carts;
	
	@OneToMany(mappedBy = "stores", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Products> products;

	@Override
	public String toString() {
		return "Stores [id=" + id + ", name=" + name + ", description=" + description + ", address=" + address
				+ ", phone=" + phone + ", openingTime=" + openingTime + ", closingTime=" + closingTime + ", dayOff="
				+ dayOff + ", latitude=" + latitude + ", longitude=" + longitude + ", photo=" + Arrays.toString(photo)
				+ ", storeCategory=" + storeCategory + "]";

	}
	
	public enum ApprovalStatus {
	    Pending,   // 審核中
	    Approved,  // 審核通過
	    Rejected   // 駁回
	}
};