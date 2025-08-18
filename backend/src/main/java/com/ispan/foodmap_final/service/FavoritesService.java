package com.ispan.foodmap_final.service;

import java.util.List;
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

	/**
	 * 是否已收藏
	 *
	 * @param memberId 會員 ID
	 * @param storeId  店家 ID
	 * @return true 已收藏；false 未收藏
	 */
	@Transactional(readOnly = true)
	public boolean isFavorited(Integer memberId, Integer storeId) {
		return favoritesRepo.existsByMembers_MemberIdAndStores_Id(memberId, storeId);
	}

	/**
	 * 查詢某會員的收藏清單（依建立時間由新到舊）
	 *
	 * @param memberId 會員 ID
	 * @return 該會員的所有收藏列表
	 */
	@Transactional(readOnly = true)
	public List<Favorites> findByMemberId(Integer memberId) {
		return favoritesRepo.findAllByMembers_MemberIdOrderByCreatedAtDesc(memberId);
	}

	/**
	 * 查詢某店家被收藏的總數
	 *
	 * @param storeId 店家 ID
	 * @return 被收藏次數（long 對應 DB COUNT，較安全）
	 */
	@Transactional(readOnly = true)
	public long countByStoreId(Integer storeId) {
		return favoritesRepo.countByStores_Id(storeId);
	}

	/**
	 * 切換收藏狀態（常用於前端「愛心」按一下）
	 * 
	 * <p>
	 * 若原本已收藏 → 取消收藏並回傳 false（代表現在狀態：未收藏）
	 * <p>
	 * 若原本未收藏 → 新增收藏並回傳 true（代表現在狀態：已收藏）
	 * <p>
	 *
	 * @param memberId 會員 ID
	 * @param storeId  店家 ID
	 * @return 切換後的狀態：true=已收藏 / false=未收藏
	 */
	public boolean changeFavorite(Integer memberId, Integer storeId) {
		// 目前是否已收藏
		boolean exists = favoritesRepo.existsByMembers_MemberIdAndStores_Id(memberId, storeId);

		if (exists) {
			// 已收藏 -> 取消收藏
			favoritesRepo.deleteByMembers_MemberIdAndStores_Id(memberId, storeId);
			return false;// 切換後狀態：未收藏
		} else {
			// 未收藏 -> 新增收藏（成功才是已收藏）
			return addFavorite(memberId, storeId) != null;// true=新增成功(已收藏)
		}
	}

	/**
	 * 查詢某店被哪些人收藏（依建立時間由新到舊）
	 *
	 * @param storeId 店家 ID
	 * @return 此店家的收藏列表
	 */
	public List<Favorites> findByStoreId(Integer storeId) {
		return favoritesRepo.findAllByStores_IdOrderByCreatedAtDesc(storeId);
	}
}
