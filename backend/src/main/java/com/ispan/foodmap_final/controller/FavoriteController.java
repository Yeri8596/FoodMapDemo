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

		FavoriteResponseDto response = new FavoriteResponseDto();

		if (favorite != null) {
			response.setSuccess(true);
			response.setMessage("新增收藏成功");
			response.setFavorited(true);
			response.setFavoriteId(favorite.getFavoriteId());
			response.setMemberId(request.getMemberId());
			response.setStoreId(request.getStoreId());
			response.setStoreName(favorite.getStores().getName());
			response.setStoreImage(favorite.getStores().getPhoto());
			response.setStoreAddress(favorite.getStores().getAddress());
			response.setCreatedAt(favorite.getCreatedAt());
			response.setUpdatedAt(favorite.getUpdatedAt());
			response.setFavorited(favorite.getIsActive());

			return ResponseEntity.ok(response);
		} else {
			response.setSuccess(false);
			response.setMessage("新增失敗：會員或店家不存在");
			response.setFavorited(false);

			return ResponseEntity.badRequest().body(response);
		}
	}

	/**
	 * 查詢單筆收藏
	 */
	@GetMapping("/{id}")
	public ResponseEntity<FavoriteResponseDto> getFavoriteById(@PathVariable Integer id) {
		Optional<Favorites> op = favoritesService.findById(id);
		FavoriteResponseDto response = new FavoriteResponseDto();

		if (op.isPresent()) {
			Favorites favorite = op.get();
			response.setSuccess(true);
			response.setMessage("查詢成功");
			response.setFavorited(favorite.getIsActive());
			response.setFavoriteId(favorite.getFavoriteId());
			response.setMemberId(favorite.getMembers().getMemberId());
			response.setStoreId(favorite.getStores().getId());
			response.setStoreName(favorite.getStores().getName());
			response.setStoreImage(favorite.getStores().getPhoto());
			response.setStoreAddress(favorite.getStores().getAddress());
			response.setCreatedAt(favorite.getCreatedAt());
			response.setUpdatedAt(favorite.getUpdatedAt());

			return ResponseEntity.ok(response);
		} else {
			response.setSuccess(false);
			response.setMessage("查無此收藏");
			response.setFavorited(false);

			return ResponseEntity.status(404).body(response);
		}
	}

	/**
	 * 取消收藏
	 */
	@DeleteMapping("/members/{memberId}/stores/{storeId}")
	public ResponseEntity<FavoriteResponseDto> deleteFavorite(@PathVariable Integer memberId,
			@PathVariable Integer storeId) {
		boolean deleted = favoritesService.removeFavorite(memberId, storeId);

		FavoriteResponseDto response = new FavoriteResponseDto();
		if (deleted) {
			response.setSuccess(true);
			response.setMessage("刪除成功");
			response.setFavorited(false); // 刪除後狀態：未收藏
			response.setMemberId(memberId);
			response.setStoreId(storeId);

			return ResponseEntity.ok(response);
		} else {
			response.setSuccess(false);
			response.setMessage("刪除失敗，收藏不存在");
			response.setFavorited(false);
			response.setMemberId(memberId);
			response.setStoreId(storeId);

			return ResponseEntity.status(404).body(response);
		}
	}

	/**
	 * 是否已收藏（true=已收藏 / false=未收藏）
	 */
	@GetMapping("/members/{memberId}/stores/{storeId}/exists")
	public ResponseEntity<FavoriteResponseDto> exists(@PathVariable Integer memberId, @PathVariable Integer storeId) {
		boolean ok = favoritesService.isFavorited(memberId, storeId);

		FavoriteResponseDto response = new FavoriteResponseDto();

		response.setSuccess(true);
		response.setMessage(ok ? "已收藏" : "未收藏");
		response.setFavorited(ok);
		response.setMemberId(memberId);
		response.setStoreId(storeId);

		return ResponseEntity.ok(response);
	}

	/**
	 * 會員的收藏清單（依建立時間由新到舊）
	 */
	@GetMapping("/members/{memberId}")
	public List<FavoriteResponseDto> listByMember(@PathVariable Integer memberId) {
		List<Favorites> list = favoritesService.findByMemberId(memberId);
		List<FavoriteResponseDto> result = new ArrayList<>();

		for (Favorites favorite : list) {
			FavoriteResponseDto response = new FavoriteResponseDto();

			response.setSuccess(true);
			response.setMessage("OK");
			response.setFavorited(favorite.getIsActive());
			response.setFavoriteId(favorite.getFavoriteId());
			response.setMemberId(favorite.getMembers().getMemberId());
			response.setStoreId(favorite.getStores().getId());
			response.setStoreName(favorite.getStores().getName());
			response.setStoreImage(favorite.getStores().getPhoto());
			response.setStoreAddress(favorite.getStores().getAddress());
			response.setCreatedAt(favorite.getCreatedAt());
			response.setUpdatedAt(favorite.getUpdatedAt());

			result.add(response);
		}
		return result;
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

		// 建立回傳用的 DTO
		FavoriteResponseDto response = new FavoriteResponseDto();

		// 判斷目前的狀態
		if (changeFavorite) {
			// 切換後是「已收藏」的狀態 → 再查回那一筆收藏資料
			Favorites favorite = favoritesService.addFavorite(request.getMemberId(), request.getStoreId());

			// 回傳收藏成功的資料
			response.setSuccess(true);
			response.setMessage("已加入收藏");
			response.setFavorited(true);
			response.setFavoriteId(favorite.getFavoriteId());
			response.setMemberId(request.getMemberId());
			response.setStoreId(request.getStoreId());
			response.setStoreName(favorite.getStores().getName());
			response.setStoreImage(favorite.getStores().getPhoto());
			response.setCreatedAt(favorite.getCreatedAt());
			response.setUpdatedAt(favorite.getUpdatedAt());

			return ResponseEntity.ok(response);
		} else {
			// 切換後是「取消收藏」的狀態
			response.setSuccess(true);
			response.setMessage("已取消收藏");
			response.setFavorited(false);
			response.setFavoriteId(null);
			response.setMemberId(request.getMemberId());
			response.setStoreId(request.getStoreId());

			return ResponseEntity.ok(response);
		}
	}

}