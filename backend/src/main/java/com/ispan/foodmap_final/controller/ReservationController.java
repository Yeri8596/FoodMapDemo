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

import jakarta.servlet.http.HttpServletRequest;

import com.ispan.foodmap_final.dto.review.ApiResponse;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

	@Autowired
	private ReservationService reservationService;

	/**
	 * 新增訂位
	 */
	@PostMapping
	public ResponseEntity<ApiResponse<ReservationResponseDto>> createReservation(
			@RequestBody ReservationRequestDto request) {
		Reservations reservation = reservationService.addReservation(request.getMemberId(), request.getStoreId(),
				request.getReservationTime(), request.getReservationPeople(), request.getReservationNote(),
				request.getReservationStatus());

		if (reservation != null) {
			ReservationResponseDto dto = reservationService.toDto(reservation);
			return ResponseEntity.ok(ApiResponse.success("新增成功", dto));
		} else {
			return ResponseEntity.badRequest().body(ApiResponse.fail("新增失敗，會員或店家不存在"));
		}
	}

	/**
	 * 查詢單筆訂位
	 */
	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<ReservationResponseDto>> getReservationById(@PathVariable Integer id) {
		Optional<Reservations> op = reservationService.findById(id);

		if (op.isPresent()) {
			ReservationResponseDto dto = reservationService.toDto(op.get());
			return ResponseEntity.ok(ApiResponse.success("查詢成功", dto));
		} else {
			return ResponseEntity.status(404).body(ApiResponse.fail("查無此訂位"));
		}
	}

	/**
	 * 查詢某會員的所有訂位
	 */
	@GetMapping("/member/{memberId}")
	public ResponseEntity<ApiResponse<?>> getReservationsByMember(@PathVariable Integer memberId,
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {

		var pageData = reservationService.findByMemberId(memberId, page, size);
		return ResponseEntity.ok(ApiResponse.success("查詢成功", pageData));
	}

	/**
	 * 查詢某店家的所有訂位
	 */
	@GetMapping("/store/{storeId}")
	public ResponseEntity<ApiResponse<List<ReservationResponseDto>>> getReservationsByStore(
			@PathVariable Integer storeId) {
		List<Reservations> list = reservationService.findByStoreId(storeId);
		List<ReservationResponseDto> responses = new ArrayList<>();

		for (Reservations r : list) {
			responses.add(reservationService.toDto(r));
		}

		return ResponseEntity.ok(ApiResponse.success("查詢成功", responses));
	}

	/**
	 * 更新訂位
	 */
	@PutMapping("/{id}")
	public ResponseEntity<ApiResponse<ReservationResponseDto>> updateReservation(@PathVariable Integer id,
			@RequestBody ReservationRequestDto request) {

		Optional<Reservations> op = reservationService.updateReservation(id, request.getReservationPeople(),
				request.getReservationNote(), request.getReservationTime(), request.getReservationStatus());

		if (op.isPresent()) {
			ReservationResponseDto dto = reservationService.toDto(op.get());
			return ResponseEntity.ok(ApiResponse.success("更新成功", dto));
		} else {
			return ResponseEntity.status(404).body(ApiResponse.fail("更新失敗，訂位不存在"));
		}
	}

	/**
	 * 將訂位狀態改為「已訂位」
	 */
	@PutMapping("/{id}/confirm")
	public ResponseEntity<ApiResponse<ReservationResponseDto>> confirmReservation(@PathVariable Integer id,
			HttpServletRequest request) {
		Integer storeId = (Integer) request.getAttribute("storeId");
		
		Optional<Reservations> op = reservationService.confirm(id, storeId);

		if (op.isPresent()) {
			ReservationResponseDto dto = reservationService.toDto(op.get());
			return ResponseEntity.ok(ApiResponse.success("已確認訂位", dto));
		} else {
			return ResponseEntity.status(404).body(ApiResponse.fail("確認失敗，訂位不存在"));
		}
	}

	/**
	 * 將訂位狀態改為「取消訂位」
	 */
	@PutMapping("/{id}/cancel")
	public ResponseEntity<ApiResponse<ReservationResponseDto>> cancelReservation(@PathVariable Integer id,
			HttpServletRequest request) {
		Integer storeId = (Integer) request.getAttribute("storeId");

		Optional<Reservations> op = reservationService.cancel(id, storeId);

		if (op.isPresent()) {
			ReservationResponseDto dto = reservationService.toDto(op.get());
			return ResponseEntity.ok(ApiResponse.success("已取消訂位", dto));
		} else {
			return ResponseEntity.status(404).body(ApiResponse.fail("取消失敗，訂位不存在"));
		}
	}

	/**
	 * 刪除訂位
	 */
	@DeleteMapping("/{id}")
	public ResponseEntity<ApiResponse<String>> deleteReservation(@PathVariable Integer id) {
		Optional<Reservations> op = reservationService.findById(id);

		if (op.isPresent()) {
			reservationService.deleteById(id);
			return ResponseEntity.ok(ApiResponse.success("刪除成功", null));
		} else {
			return ResponseEntity.status(404).body(ApiResponse.fail("刪除失敗，訂位不存在"));
		}
	}

	/**
	 * 查詢某會員的最新一筆訂位
	 */
	@GetMapping("/member/{memberId}/latest")
	public ResponseEntity<ApiResponse<ReservationResponseDto>> getLatestReservationByMember(
			@PathVariable Integer memberId) {
		Reservations reservation = reservationService.findLatestReservationByMember(memberId);

		if (reservation != null) {
			ReservationResponseDto dto = reservationService.toDto(reservation);
			return ResponseEntity.ok(ApiResponse.success("查詢成功", dto));
		} else {
			return ResponseEntity.status(404).body(ApiResponse.fail("查無訂位紀錄"));
		}
	}

	/**
	 * 查詢某店家依狀態的所有訂位
	 */
	@GetMapping("/store/{storeId}/status/{status}")
	public ResponseEntity<ApiResponse<List<ReservationResponseDto>>> getReservationsByStoreAndStatus(
			@PathVariable Integer storeId, @PathVariable String status) {

		List<Reservations> list = reservationService.findByStoreAndStatus(storeId, status);
		List<ReservationResponseDto> responses = new ArrayList<>();

		for (Reservations r : list) {
			responses.add(reservationService.toDto(r));
		}

		return ResponseEntity.ok(ApiResponse.success("查詢成功", responses));
	}

	/**
	 * 查詢某店家在指定時間區間內的所有訂位
	 */
	@GetMapping("/store/{storeId}/between")
	public ResponseEntity<ApiResponse<List<ReservationResponseDto>>> getReservationsByStoreBetween(
			@PathVariable Integer storeId,
			@RequestParam("start") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date start,
			@RequestParam("end") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date end) {

		List<Reservations> list = reservationService.findByStoreBetween(storeId, start, end);
		List<ReservationResponseDto> responses = new ArrayList<>();

		for (Reservations r : list) {
			responses.add(reservationService.toDto(r));
		}

		return ResponseEntity.ok(ApiResponse.success("查詢成功", responses));
	}
}
