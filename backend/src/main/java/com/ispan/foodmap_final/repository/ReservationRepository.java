package com.ispan.foodmap_final.repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.ispan.foodmap_final.model.Reservations;

public interface ReservationRepository extends JpaRepository<Reservations, Integer> {
	// 消費者所有訂位（依建立時間新到舊）
	List<Reservations> findByMember_MemberIdOrderByCreatedTimeDesc(Integer memberId);

	// 店家所有訂位（依訂位時間近到遠）
	List<Reservations> findByStoreIdOrderByReservationTimeDesc(Integer storeId);

	// 查某店家在一段時間內的訂位（做行事曆/檢視用）
	List<Reservations> findByStoreIdAndReservationTimeBetweenOrderByReservationTimeAsc(Integer storeId, Date start,
			Date end);

	// 查消費者最近一次訂位
	Optional<Reservations> findTopByMember_MemberIdOrderByCreatedTimeDesc(Integer memberId);

	// 檢查同店家同時間是否已有訂位（簡單防重複）
	boolean existsByStoreIdAndReservationTime(Integer storeId, Date reservationTime);

	// 依狀態查（例如後台篩選）
	List<Reservations> findByStoreIdAndReservationStatus(Integer storeId, String status);

	// 支援分頁的查詢會員訂位
	Page<Reservations> findByMember_MemberId(Integer memberId, Pageable pageable);
}
