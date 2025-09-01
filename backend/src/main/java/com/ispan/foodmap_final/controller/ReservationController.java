package com.ispan.foodmap_final.controller;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
	 * 查詢某會員的所有訂位（依建立時間新到舊）
	 */
	@GetMapping("/member/{memberId}")
	public ResponseEntity<List<ReservationResponseDto>> getReservationsByMember(@PathVariable Integer memberId) {
		var list = reservationService.findByMemberId(memberId);

		List<ReservationResponseDto> responses = new ArrayList<>();
		for (Reservations reservation : list) {
			ReservationResponseDto dto = new ReservationResponseDto();
			dto.setSuccess(true);
			dto.setMessage("查詢成功");
			dto.setReservationId(reservation.getReservationId());
			dto.setMemberId(reservation.getMember().getMemberId());
			dto.setStoreId(reservation.getStore().getId());
			dto.setReservationTime(reservation.getReservationTime());
			dto.setReservationPeople(reservation.getReservationPeople());
			dto.setReservationNote(reservation.getReservationNote());
			dto.setReservationStatus(reservation.getReservationStatus());
			dto.setCreatedTime(reservation.getCreatedTime());
			responses.add(dto);
		}

		return ResponseEntity.ok(responses);
	}

	/**
	 * 查詢某店家的所有訂位（依訂位時間近到遠）
	 */
	@GetMapping("/store/{storeId}")
	public ResponseEntity<List<ReservationResponseDto>> getReservationsByStore(@PathVariable Integer storeId) {
		var list = reservationService.findByStoreId(storeId);

		List<ReservationResponseDto> responses = new ArrayList<>();
		for (Reservations reservation : list) {
			ReservationResponseDto dto = new ReservationResponseDto();
			dto.setSuccess(true);
			dto.setMessage("查詢成功");
			dto.setReservationId(reservation.getReservationId());
			dto.setMemberId(reservation.getMember().getMemberId());
			dto.setStoreId(reservation.getStore().getId());
			dto.setReservationTime(reservation.getReservationTime());
			dto.setReservationPeople(reservation.getReservationPeople());
			dto.setReservationNote(reservation.getReservationNote());
			dto.setReservationStatus(reservation.getReservationStatus());
			dto.setCreatedTime(reservation.getCreatedTime());
			responses.add(dto);
		}

		return ResponseEntity.ok(responses);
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
	 * 將訂位狀態改為「已訂位」
	 */
	@PutMapping("/{id}/confirm")
	public ResponseEntity<ReservationResponseDto> confirmReservation(@PathVariable Integer id) {
		Optional<Reservations> op = reservationService.confirm(id);
		ReservationResponseDto response = new ReservationResponseDto();

		if (op.isPresent()) {
			Reservations reservation = op.get();
			response.setSuccess(true);
			response.setMessage("已確認訂位");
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
			response.setMessage("確認失敗，訂位不存在");
			
			return ResponseEntity.status(404).body(response);
		}
	}

	/**
	 * 將訂位狀態改為「取消訂位」
	 */
	@PutMapping("/{id}/cancel")
	public ResponseEntity<ReservationResponseDto> cancelReservation(@PathVariable Integer id) {
		Optional<Reservations> op = reservationService.cancel(id);
		ReservationResponseDto response = new ReservationResponseDto();

		if (op.isPresent()) {
			Reservations reservation = op.get();
			response.setSuccess(true);
			response.setMessage("已取消訂位");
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
			response.setMessage("取消失敗，訂位不存在");
			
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

	/**
	 * 查詢某會員的最新一筆訂位
	 */
	@GetMapping("/member/{memberId}/latest")
	public ResponseEntity<ReservationResponseDto> getLatestReservationByMember(@PathVariable Integer memberId) {
		Reservations reservation = reservationService.findLatestReservationByMember(memberId);

		ReservationResponseDto response = new ReservationResponseDto();
		if (reservation != null) {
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
			response.setMessage("查無訂位紀錄");

			return ResponseEntity.status(404).body(response);
		}
	}

	/**
	 * 查詢某店家依狀態的所有訂位（待確認 / 已訂位 / 取消訂位）
	 */
	@GetMapping("/store/{storeId}/status/{status}")
	public ResponseEntity<List<ReservationResponseDto>> getReservationsByStoreAndStatus(@PathVariable Integer storeId,
			@PathVariable String status) {

		var list = reservationService.findByStoreAndStatus(storeId, status);

		List<ReservationResponseDto> responses = new ArrayList<>();
		for (Reservations reservation : list) {
			ReservationResponseDto dto = new ReservationResponseDto();
			dto.setSuccess(true);
			dto.setMessage("查詢成功");
			dto.setReservationId(reservation.getReservationId());
			dto.setMemberId(reservation.getMember().getMemberId());
			dto.setStoreId(reservation.getStore().getId());
			dto.setReservationTime(reservation.getReservationTime());
			dto.setReservationPeople(reservation.getReservationPeople());
			dto.setReservationNote(reservation.getReservationNote());
			dto.setReservationStatus(reservation.getReservationStatus());
			dto.setCreatedTime(reservation.getCreatedTime());
			responses.add(dto);
		}
		return ResponseEntity.ok(responses);
	}

	/**
	 * 查詢某店家在指定時間區間內的所有訂位
	 */
	@GetMapping("/store/{storeId}/between")
	public ResponseEntity<List<ReservationResponseDto>> getReservationsByStoreBetween(@PathVariable Integer storeId,
			@RequestParam("start") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date start,
			@RequestParam("end") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date end) {

		var list = reservationService.findByStoreBetween(storeId, start, end);

		List<ReservationResponseDto> responses = new ArrayList<>();
		for (Reservations reservation : list) {
			ReservationResponseDto dto = new ReservationResponseDto();
			dto.setSuccess(true);
			dto.setMessage("查詢成功");
			dto.setReservationId(reservation.getReservationId());
			dto.setMemberId(reservation.getMember().getMemberId());
			dto.setStoreId(reservation.getStore().getId());
			dto.setReservationTime(reservation.getReservationTime());
			dto.setReservationPeople(reservation.getReservationPeople());
			dto.setReservationNote(reservation.getReservationNote());
			dto.setReservationStatus(reservation.getReservationStatus());
			dto.setCreatedTime(reservation.getCreatedTime());
			responses.add(dto);
		}
		return ResponseEntity.ok(responses);
	}
}
