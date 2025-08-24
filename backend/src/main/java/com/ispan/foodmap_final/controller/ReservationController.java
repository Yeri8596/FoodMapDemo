package com.ispan.foodmap_final.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.dto.reservation.ReservationRequestDto;
import com.ispan.foodmap_final.dto.reservation.ReservationResponseDto;
import com.ispan.foodmap_final.model.Reservations;
import com.ispan.foodmap_final.service.ReservationService;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 負責處理訂位（Reservations）的 API 請求，包括新增、查詢、更新、刪除、狀態變更與清單查詢。
 */
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

	@Autowired
	private ReservationService reservationService;

	/**
	 * 新增訂位
	 */
	@PostMapping
	public ResponseEntity<ReservationResponseDto> createReservation(@RequestBody ReservationRequestDto request) {

		Reservations reservation = reservationService.addReservation(request.getMemberId(), request.getStoreId(),
				request.getReservationTime(), request.getReservationPeople(), request.getReservationNote(),
				request.getReservationStatus());

		ReservationResponseDto response = new ReservationResponseDto();

		if (reservation != null) {
			response.setSuccess(true);
			response.setMessage("新增成功");
			response.setReservationId(reservation.getReservationId());
			response.setMemberId(reservation.getMember().getMemberId());
			response.setStoreId(reservation.getStore().getId());
			response.setReservationTime(reservation.getReservationTime());
			response.setReservationPeople(reservation.getReservationPeople());
			response.setReservationNote(reservation.getReservationNote());
			response.setReservationStatus(reservation.getReservationStatus());
			response.setCreatedTime(reservation.getCreatedTime());

			return ResponseEntity.ok(response);
		} else {
			response.setSuccess(false);
			response.setMessage("新增失敗，會員或店家不存在");

			return ResponseEntity.badRequest().body(response);
		}
	}

	/**
	 * 查詢單筆訂位
	 */
	@GetMapping("/{id}")
	public ResponseEntity<ReservationResponseDto> getReservationById(@PathVariable Integer id) {
		Optional<Reservations> op = reservationService.findById(id);
		ReservationResponseDto response = new ReservationResponseDto();

		if (op.isPresent()) {
			Reservations reservation = op.get();
			response.setSuccess(true);
			response.setMessage("查詢成功");
			response.setReservationId(reservation.getReservationId());
			response.setMemberId(reservation.getMember().getMemberId());
			response.setStoreId(reservation.getStore().getId());
			response.setReservationTime(reservation.getReservationTime());
			response.setReservationPeople(reservation.getReservationPeople());
			response.setReservationNote(reservation.getReservationNote());
			response.setReservationStatus(reservation.getReservationStatus());
			response.setCreatedTime(reservation.getCreatedTime());

			return ResponseEntity.ok(response);
		} else {
			response.setSuccess(false);
			response.setMessage("查無此訂位");

			return ResponseEntity.status(404).body(response);
		}
	}

	/**
	 * 更新訂位
	 */
	@PutMapping("/{id}")
	public ResponseEntity<ReservationResponseDto> updateReservation(@PathVariable Integer id,
			@RequestBody ReservationRequestDto request) {

		Optional<Reservations> op = reservationService.updateReservation(id, request.getReservationPeople(),
				request.getReservationNote(), request.getReservationTime(), request.getReservationStatus());

		ReservationResponseDto response = new ReservationResponseDto();

		if (op.isPresent()) {
			Reservations reservation = op.get();
			response.setSuccess(true);
			response.setMessage("更新成功");
			response.setReservationId(reservation.getReservationId());
			response.setMemberId(reservation.getMember().getMemberId());
			response.setStoreId(reservation.getStore().getId());
			response.setReservationTime(reservation.getReservationTime());
			response.setReservationPeople(reservation.getReservationPeople());
			response.setReservationNote(reservation.getReservationNote());
			response.setReservationStatus(reservation.getReservationStatus());
			response.setCreatedTime(reservation.getCreatedTime());

			return ResponseEntity.ok(response);
		} else {
			response.setSuccess(false);
			response.setMessage("更新失敗，訂位不存在");

			return ResponseEntity.status(404).body(response);
		}
	}

	/**
	 * 刪除訂位
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<ReservationResponseDto> deleteReservation(@PathVariable Integer id) {
		Optional<Reservations> op = reservationService.findById(id);
		ReservationResponseDto response = new ReservationResponseDto();

		if (op.isPresent()) {
			reservationService.deleteById(id);
			response.setSuccess(true);
			response.setMessage("刪除成功");
			return ResponseEntity.ok(response);
		} else {
			response.setSuccess(false);
			response.setMessage("刪除失敗，訂位不存在");

			return ResponseEntity.status(404).body(response);
		}
	}

}
