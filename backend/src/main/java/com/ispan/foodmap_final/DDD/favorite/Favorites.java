package com.ispan.foodmap_final.DDD.favorite;

import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;

import com.ispan.foodmap_final.DDD.member.Members;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

@Entity
@Table(name = "favorites")
public class Favorites {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer favoriteId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "members_id")
	private Members members;

//	@ManyToOne(fetch = FetchType.LAZY)
//	@JoinColumn(name = "stores_id")
//	private Stores stores;

	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@Temporal(TemporalType.TIMESTAMP)
	private Date createdAt;

	@PrePersist
	public void onCreate() {
		if (createdAt == null) {
			createdAt = new Date();
		}
	}

	public Favorites() {
	}

	public Integer getFavoriteId() {
		return favoriteId;
	}

	public void setFavoriteId(Integer favoriteId) {
		this.favoriteId = favoriteId;
	}

	public Members getMembers() {
		return members;
	}

	public void setMembers(Members members) {
		this.members = members;
	}

//	public Stores getStores() {
//		return stores;
//	}
//
//	public void setStores(Stores stores) {
//		this.stores = stores;
//	}

	public Date getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Date createdAt) {
		this.createdAt = createdAt;
	}

}
