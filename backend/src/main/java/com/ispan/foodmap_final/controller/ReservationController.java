package com.ispan.foodmap_final.controller;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.dto.reservation.ReservationRequestDto;
import com.ispan.foodmap_final.dto.reservation.ReservationResponseDto;
import com.ispan.foodmap_final.model.Reservations;
import com.ispan.foodmap_final.service.ReservationService;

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

		if (reservation != null) {
			ReservationResponseDto dto = reservationService.toDto(reservation);
			dto.setSuccess(true);
			dto.setMessage("新增成功");
			return ResponseEntity.ok(dto);
		} else {
			ReservationResponseDto dto = new ReservationResponseDto();
			dto.setSuccess(false);
			dto.setMessage("新增失敗，會員或店家不存在");
			return ResponseEntity.badRequest().body(dto);
		}
	}

	/**
	 * 查詢單筆訂位
	 */
	@GetMapping("/{id}")
	public ResponseEntity<ReservationResponseDto> getReservationById(@PathVariable Integer id) {
		Optional<Reservations> op = reservationService.findById(id);

		if (op.isPresent()) {
			Reservations reservation = op.get();
			ReservationResponseDto dto = reservationService.toDto(reservation);
			dto.setSuccess(true);
			dto.setMessage("查詢成功");
			return ResponseEntity.ok(dto);
		} else {
			ReservationResponseDto dto = new ReservationResponseDto();
			dto.setSuccess(false);
			dto.setMessage("查無此訂位");
			return ResponseEntity.status(404).body(dto);
		}
	}

	/**
	 * 查詢某會員的所有訂位
	 */
	@GetMapping("/member/{memberId}")
	public ResponseEntity<List<ReservationResponseDto>> getReservationsByMember(@PathVariable Integer memberId) {
		var list = reservationService.findByMemberId(memberId);
		List<ReservationResponseDto> responses = new ArrayList<>();

		for (Reservations reservation : list) {
			ReservationResponseDto dto = reservationService.toDto(reservation);
			dto.setSuccess(true);
			dto.setMessage("查詢成功");
			responses.add(dto);
		}

		return ResponseEntity.ok(responses);
	}

	/**
	 * 查詢某店家的所有訂位
	 */
	@GetMapping("/store/{storeId}")
	public ResponseEntity<List<ReservationResponseDto>> getReservationsByStore(@PathVariable Integer storeId) {
		var list = reservationService.findByStoreId(storeId);
		List<ReservationResponseDto> responses = new ArrayList<>();

		for (Reservations reservation : list) {
			ReservationResponseDto dto = reservationService.toDto(reservation);
			dto.setSuccess(true);
			dto.setMessage("查詢成功");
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

		if (op.isPresent()) {
			Reservations reservation = op.get();
			ReservationResponseDto dto = reservationService.toDto(reservation);
			dto.setSuccess(true);
			dto.setMessage("更新成功");
			return ResponseEntity.ok(dto);
		} else {
			ReservationResponseDto dto = new ReservationResponseDto();
			dto.setSuccess(false);
			dto.setMessage("更新失敗，訂位不存在");
			return ResponseEntity.status(404).body(dto);
		}
	}

	/**
	 * 將訂位狀態改為「已訂位」
	 */
	@PutMapping("/{id}/confirm")
	public ResponseEntity<ReservationResponseDto> confirmReservation(@PathVariable Integer id) {
		Optional<Reservations> op = reservationService.confirm(id);

		if (op.isPresent()) {
			Reservations reservation = op.get();
			ReservationResponseDto dto = reservationService.toDto(reservation);
			dto.setSuccess(true);
			dto.setMessage("已確認訂位");
			return ResponseEntity.ok(dto);
		} else {
			ReservationResponseDto dto = new ReservationResponseDto();
			dto.setSuccess(false);
			dto.setMessage("確認失敗，訂位不存在");
			return ResponseEntity.status(404).body(dto);
		}
	}

	/**
	 * 將訂位狀態改為「取消訂位」
	 */
	@PutMapping("/{id}/cancel")
	public ResponseEntity<ReservationResponseDto> cancelReservation(@PathVariable Integer id) {
		Optional<Reservations> op = reservationService.cancel(id);

		if (op.isPresent()) {
			Reservations reservation = op.get();
			ReservationResponseDto dto = reservationService.toDto(reservation);
			dto.setSuccess(true);
			dto.setMessage("已取消訂位");
			return ResponseEntity.ok(dto);
		} else {
			ReservationResponseDto dto = new ReservationResponseDto();
			dto.setSuccess(false);
			dto.setMessage("取消失敗，訂位不存在");
			return ResponseEntity.status(404).body(dto);
		}
	}

	/**
	 * 刪除訂位
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<ReservationResponseDto> deleteReservation(@PathVariable Integer id) {
		Optional<Reservations> op = reservationService.findById(id);

		if (op.isPresent()) {
			reservationService.deleteById(id);
			ReservationResponseDto dto = new ReservationResponseDto();
			dto.setSuccess(true);
			dto.setMessage("刪除成功");
			return ResponseEntity.ok(dto);
		} else {
			ReservationResponseDto dto = new ReservationResponseDto();
			dto.setSuccess(false);
			dto.setMessage("刪除失敗，訂位不存在");
			return ResponseEntity.status(404).body(dto);
		}
	}

	/**
	 * 查詢某會員的最新一筆訂位
	 */
	@GetMapping("/member/{memberId}/latest")
	public ResponseEntity<ReservationResponseDto> getLatestReservationByMember(@PathVariable Integer memberId) {
		Reservations reservation = reservationService.findLatestReservationByMember(memberId);

		if (reservation != null) {
			ReservationResponseDto dto = reservationService.toDto(reservation);
			dto.setSuccess(true);
			dto.setMessage("查詢成功");
			return ResponseEntity.ok(dto);
		} else {
			ReservationResponseDto dto = new ReservationResponseDto();
			dto.setSuccess(false);
			dto.setMessage("查無訂位紀錄");
			return ResponseEntity.status(404).body(dto);
		}
	}

	/**
	 * 查詢某店家依狀態的所有訂位
	 */
	@GetMapping("/store/{storeId}/status/{status}")
	public ResponseEntity<List<ReservationResponseDto>> getReservationsByStoreAndStatus(@PathVariable Integer storeId,
			@PathVariable String status) {
		var list = reservationService.findByStoreAndStatus(storeId, status);
		List<ReservationResponseDto> responses = new ArrayList<>();

		for (Reservations reservation : list) {
			ReservationResponseDto dto = reservationService.toDto(reservation);
			dto.setSuccess(true);
			dto.setMessage("查詢成功");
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
			ReservationResponseDto dto = reservationService.toDto(reservation);
			dto.setSuccess(true);
			dto.setMessage("查詢成功");
			responses.add(dto);
		}

		return ResponseEntity.ok(responses);
	}
}
