package com.ispan.foodmap_final.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.dto.favorite.FavoriteRequestDto;
import com.ispan.foodmap_final.dto.favorite.FavoriteResponseDto;
import com.ispan.foodmap_final.model.Favorites;
import com.ispan.foodmap_final.service.FavoritesService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping(("/api/favorites"))
public class FavoriteController {

	@Autowired
	private FavoritesService favoritesService;

	/**
	 * 新增一筆收藏
	 */
	@PostMapping("/members/{memberId}")
	public ResponseEntity<FavoriteResponseDto> createFavorite(@RequestBody FavoriteRequestDto request) {
		Favorites favorite = favoritesService.addFavorite(request.getMemberId(), request.getStoreId());

		if (favorite != null) {
			FavoriteResponseDto dto = favoritesService.toDto(favorite);

			dto.setSuccess(true);
			dto.setMessage("新增收藏成功");
			return ResponseEntity.ok(dto);
		} else {
			FavoriteResponseDto dto = new FavoriteResponseDto();

			dto.setSuccess(false);
			dto.setMessage("新增失敗：會員或店家不存在");
			dto.setFavorited(false);
			return ResponseEntity.badRequest().body(dto);
		}
	}

	/**
	 * 查詢單筆收藏
	 */
	@GetMapping("/{id}")
	public ResponseEntity<FavoriteResponseDto> getFavoriteById(@PathVariable Integer id) {
		Optional<Favorites> op = favoritesService.findById(id);
		if (op.isPresent()) {
			Favorites favorite = op.get();
			FavoriteResponseDto dto = favoritesService.toDto(favorite);

			dto.setSuccess(true);
			dto.setMessage("查詢成功");
			return ResponseEntity.ok(dto);
		} else {
			FavoriteResponseDto dto = new FavoriteResponseDto();

			dto.setSuccess(false);
			dto.setMessage("查無此收藏");
			dto.setFavorited(false);
			return ResponseEntity.status(404).body(dto);
		}
	}

	/**
	 * 取消收藏
	 */
	@DeleteMapping("/members/{memberId}/stores/{storeId}")
	public ResponseEntity<FavoriteResponseDto> deleteFavorite(@PathVariable Integer memberId,
			@PathVariable Integer storeId) {
		boolean deleted = favoritesService.removeFavorite(memberId, storeId);

		if (deleted) {
			FavoriteResponseDto dto = new FavoriteResponseDto();

			dto.setSuccess(true);
			dto.setMessage("刪除成功");
			dto.setFavorited(false);
			dto.setMemberId(memberId);
			dto.setStoreId(storeId);
			return ResponseEntity.ok(dto);
		} else {
			FavoriteResponseDto dto = new FavoriteResponseDto();

			dto.setSuccess(false);
			dto.setMessage("刪除失敗，收藏不存在");
			dto.setFavorited(false);
			dto.setMemberId(memberId);
			dto.setStoreId(storeId);
			return ResponseEntity.status(404).body(dto);
		}
	}

	/**
	 * 是否已收藏（true=已收藏 / false=未收藏）
	 */
	@GetMapping("/members/{memberId}/stores/{storeId}/exists")
	public ResponseEntity<FavoriteResponseDto> exists(@PathVariable Integer memberId, @PathVariable Integer storeId) {
		boolean ok = favoritesService.isFavorited(memberId, storeId);

		FavoriteResponseDto dto = new FavoriteResponseDto();

		dto.setSuccess(true);
		dto.setMessage(ok ? "已收藏" : "未收藏");
		dto.setFavorited(ok);
		dto.setMemberId(memberId);
		dto.setStoreId(storeId);
		return ResponseEntity.ok(dto);
	}

	/**
	 * 會員的收藏清單（依建立時間由新到舊）
	 */
	@GetMapping("/members/{memberId}")
	public ResponseEntity<List<FavoriteResponseDto>> listByMember(@PathVariable Integer memberId) {
		List<Favorites> list = favoritesService.findByMemberId(memberId);
		List<FavoriteResponseDto> result = new ArrayList<>();

		for (Favorites favorite : list) {
			FavoriteResponseDto dto = favoritesService.toDto(favorite); // 轉 dto
			dto.setSuccess(true);
			dto.setMessage("查詢成功");
			result.add(dto);
		}
		return ResponseEntity.ok(result);
	}

	/**
	 * 店家被收藏數（回傳單純數字）
	 */
	@GetMapping("/stores/{storeId}/count")
	public ResponseEntity<Long> countByStore(@PathVariable Integer storeId) {
		long byStoreId = favoritesService.countByStoreId(storeId);

		return ResponseEntity.ok(byStoreId);
	}

	/**
	 * 切換收藏狀態（已收藏→取消；未收藏→新增）
	 */
	@PostMapping("/toggle")
	public ResponseEntity<FavoriteResponseDto> toggleFavorite(@RequestBody FavoriteRequestDto request) {
		// 呼叫 service 切換收藏狀態
		boolean changeFavorite = favoritesService.changeFavorite(request.getMemberId(), request.getStoreId());

		// 判斷目前的狀態
		if (changeFavorite) {
			// 切換後是「已收藏」的狀態 → 再查回那一筆收藏資料
			Favorites favorite = favoritesService.addFavorite(request.getMemberId(), request.getStoreId());

			// 建立回傳用的 DTO
			FavoriteResponseDto dto = favoritesService.toDto(favorite);

			// 回傳收藏成功的資料
			dto.setSuccess(true);
			dto.setMessage("已加入收藏");
			return ResponseEntity.ok(dto);
		} else {
			// 切換後是「取消收藏」的狀態
			FavoriteResponseDto dto = new FavoriteResponseDto();

			dto.setSuccess(true);
			dto.setMessage("已取消收藏");
			dto.setFavorited(false);
			dto.setFavoriteId(null);
			dto.setMemberId(request.getMemberId());
			dto.setStoreId(request.getStoreId());
			return ResponseEntity.ok(dto);
		}
	}

}