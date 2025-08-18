package com.ispan.foodmap_final.restful;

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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping(("/api/favorites"))
public class FavoriteController {

	@Autowired
	private FavoritesService favoritesService;

	/**
	 * 新增一筆收藏
	 */
	@PostMapping
	public ResponseEntity<FavoriteResponseDto> createFavorite(@RequestBody FavoriteRequestDto request) {
		Favorites favorite = favoritesService.addFavorite(request.getMemberId(), request.getStoreId());

		FavoriteResponseDto response = new FavoriteResponseDto();

		if (favorite != null) {
			response.setSuccess(true);
			response.setMessage("新增收藏成功");
			response.setFavorited(true);
			response.setMemberId(request.getMemberId());
			response.setStoreId(request.getStoreId());
			response.setCreatedAt(favorite.getCreatedAt());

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
			Favorites favorites = op.get();
			response.setSuccess(true);

		}

		return null;
	}

}
