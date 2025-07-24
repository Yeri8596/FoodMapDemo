package com.ispan.foodmap_final.DDD.reservation;

import java.util.Date;

import org.springframework.format.annotation.DateTimeFormat;

import com.ispan.foodmap_final.DDD.member.Members;

import jakarta.persistence.Column;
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
@Table(name = "reservations")
public class Reservations {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer reservationId;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "members_id")
	private Members members;

//	@ManyToOne(fetch = FetchType.LAZY)
//	@JoinColumn(name = "stores_id")
//	private Stores stores;

	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@Temporal(TemporalType.TIMESTAMP)
	private Date reservationTime;

	@Column(nullable = false)
	private Integer reservationPeople;

	private String reservationNote;

	@Column(nullable = false)
	private String reservationStatus;

	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@Temporal(TemporalType.TIMESTAMP)
	private Date createdTime;

	@PrePersist
	public void onCreate() {
		if (createdTime == null) {
			createdTime = new Date();
		}
	}

	public Reservations() {
	}

	public Integer getReservationId() {
		return reservationId;
	}

	public void setReservationId(Integer reservationId) {
		this.reservationId = reservationId;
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

	public Date getReservationTime() {
		return reservationTime;
	}

	public void setReservationTime(Date reservationTime) {
		this.reservationTime = reservationTime;
	}

	public Integer getReservationPeople() {
		return reservationPeople;
	}

	public void setReservationPeople(Integer reservationPeople) {
		this.reservationPeople = reservationPeople;
	}

	public String getReservationNote() {
		return reservationNote;
	}

	public void setReservationNote(String reservationNote) {
		this.reservationNote = reservationNote;
	}

	public String getReservationStatus() {
		return reservationStatus;
	}

	public void setReservationStatus(String reservationStatus) {
		this.reservationStatus = reservationStatus;
	}

	public Date getCreatedTime() {
		return createdTime;
	}

	public void setCreatedTime(Date createdTime) {
		this.createdTime = createdTime;
	}

}
