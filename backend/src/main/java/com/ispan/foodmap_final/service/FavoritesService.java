package com.ispan.foodmap_final.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ispan.foodmap_final.model.Favorites;
import com.ispan.foodmap_final.model.Members;
import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.repository.FavoritesRepository;
import com.ispan.foodmap_final.repository.MemberRepository;
import com.ispan.foodmap_final.repository.StoresRepository;

@Service
@Transactional
public class FavoritesService {

	@Autowired
	private FavoritesRepository favoritesRepo;

	@Autowired
	private StoresRepository storesRepo;

	@Autowired
	private MemberRepository memberRepo;

	/**
	 * 新增一筆收藏，並建立與會員（Members）與店家（Stores）的關聯
	 *
	 * @param memberId 會員 ID（外鍵）
	 * @param storeId  店家 ID（外鍵）
	 * @return 儲存完成或已存在的 Favorites 物件；若會員或店家不存在則回傳 null
	 */
	public Favorites addFavorite(Integer memberId, Integer storeId) {
		Optional<Favorites> op = favoritesRepo.findByMembers_MemberIdAndStores_Id(memberId, storeId);

		if (op.isPresent()) {
			return op.get();
		}

		Members member = memberRepo.findById(memberId).orElse(null);
		Stores store = storesRepo.findById(storeId).orElse(null);

		if (member == null || store == null) {
			return null;
		}

		Favorites favorites = new Favorites();
		favorites.setMembers(member);
		favorites.setStores(store);

		return favoritesRepo.save(favorites);
	}

	/**
	 * 查詢單筆收藏
	 *
	 * @param favoriteId 收藏主鍵
	 * @return Optional 包裹的 Favorites 物件（可能存在也可能不存在）
	 */
	@Transactional(readOnly = true)
	public Optional<Favorites> findById(Integer favoriteId) {
		return favoritesRepo.findById(favoriteId);
	}

	/**
	 * 取消收藏
	 *
	 * @param memberId 會員 ID
	 * @param storeId  店家 ID
	 * @return true = 有刪到資料；false = 原本就沒有這筆收藏
	 */
	public boolean removeFavorite(Integer memberId, Integer storeId) {
		long fav = favoritesRepo.deleteByMembers_MemberIdAndStores_Id(memberId, storeId);
		return fav > 0;
	}
}
