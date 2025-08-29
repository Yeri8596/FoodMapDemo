package com.ispan.foodmap_final.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

	private static final Logger log = LoggerFactory.getLogger(FavoritesService.class);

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
		log.info("==> [addFavorite] called, memberId={}, storeId={}", memberId, storeId);
		System.out.println("==> [FavoritesService] addFavorite called, memberId=" + memberId + ", storeId=" + storeId);
		Optional<Favorites> op = favoritesRepo.findByMembers_MemberIdAndStores_Id(memberId, storeId);

		if (op.isPresent()) {
			Favorites exist = op.get();

			// 如果存在但被取消收藏 → 恢復啟用
			if (!exist.getIsActive()) {
				exist.setIsActive(true);
				exist.setCreatedAt(new Date());
				log.info("==> [addFavorite] 收藏已存在但被取消，現在恢復收藏");
				return favoritesRepo.save(exist);
			}
			// 已經收藏中 → 直接回傳
			log.info("==> [addFavorite] 收藏已存在且啟用，直接回傳");
			return exist;
		}

		// 查會員
		Members member = memberRepo.findById(memberId).orElse(null);
		if (member == null) {
			log.error("❌ [addFavorite] Member not found, memberId={}", memberId);
			throw new RuntimeException("Member not found: " + memberId);
		}

		// 查店家
		Stores store = storesRepo.findById(storeId).orElse(null);
		if (store == null) {
			log.error("❌ [addFavorite] Store not found, storeId={}", storeId);
			throw new RuntimeException("Store not found: " + storeId);
		}

		// 新增收藏
		Favorites favorites = new Favorites();

		favorites.setMembers(member);
		favorites.setStores(store);
		favorites.setIsActive(true);
		favorites.setCreatedAt(new Date()); // 第一次收藏時間
		favorites.setUpdatedAt(new Date()); // 同步第一次收藏時間

		log.info("==> [addFavorite] 新增收藏成功, memberId={}, storeId={}", memberId, storeId);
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
		log.info("==> [findById] called, favoriteId={}", favoriteId);
		return favoritesRepo.findById(favoriteId);
	}

	/**
	 * 取消收藏(軟刪除)
	 *
	 * 將 isActive 改為 false
	 *
	 * @param memberId 會員 ID
	 * @param storeId  店家 ID
	 * @return true = 有刪到資料；false = 原本就沒有這筆收藏
	 */
	public boolean removeFavorite(Integer memberId, Integer storeId) {
		log.info("==> [removeFavorite] called, memberId={}, storeId={}", memberId, storeId);
		Optional<Favorites> op = favoritesRepo.findByMembers_MemberIdAndStores_Id(memberId, storeId);
		if (op.isPresent() && op.get().getIsActive()) {
			Favorites favorite = op.get();

			favorite.setIsActive(false);
			favorite.setUpdatedAt(new Date());
			favoritesRepo.save(favorite);
			return true;
		}
		log.info("==> [removeFavorite] 收藏已取消");
		return false;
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
		log.info("==> [isFavorited] called, memberId={}, storeId={}", memberId, storeId);
		return favoritesRepo.existsByMembers_MemberIdAndStores_IdAndIsActiveTrue(memberId, storeId);
	}

	/**
	 * 查詢某會員的收藏清單（依建立時間由新到舊）
	 *
	 * @param memberId 會員 ID
	 * @return 該會員的所有收藏列表
	 */
	@Transactional(readOnly = true)
	public List<Favorites> findByMemberId(Integer memberId) {
		log.info("==> [findByMemberId] called, memberId={}", memberId);
		return favoritesRepo.findAllByMembers_MemberIdAndIsActiveTrueOrderByCreatedAtDesc(memberId);
	}

	/**
	 * 查詢某店家被收藏的總數
	 *
	 * @param storeId 店家 ID
	 * @return 被收藏次數（long 對應 DB COUNT，較安全）
	 */
	@Transactional(readOnly = true)
	public long countByStoreId(Integer storeId) {
		log.info("==> [countByStoreId] called, storeId={}", storeId);
		return favoritesRepo.countByStores_IdAndIsActiveTrue(storeId);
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
		log.info("==> [changeFavorite] called, memberId={}, storeId={}", memberId, storeId);
		Optional<Favorites> op = favoritesRepo.findByMembers_MemberIdAndStores_Id(memberId, storeId);
		if (op.isPresent()) {
			Favorites favorite = op.get();

			if (favorite.getIsActive()) {
				// 已收藏 → 取消收藏
				favorite.setIsActive(false);
				favorite.setUpdatedAt(new Date());
				favoritesRepo.save(favorite);

				log.info("==> [changeFavorite] 已收藏 → 取消收藏");
				return false; // 現在狀態：未收藏
			} else {
				// 已存在但被取消 → 恢復收藏
				favorite.setIsActive(true);
				favorite.setUpdatedAt(new Date());
				favoritesRepo.save(favorite);

				log.info("==> [changeFavorite] 已存在但被取消 → 恢復收藏");
				return true; // 現在狀態：已收藏
			}
		} else {
			log.info("==> [changeFavorite] 從未收藏 → 新增收藏");
			// 從未收藏 → 新增收藏
			return addFavorite(memberId, storeId) != null;
		}
	}

	/**
	 * 查詢某店被哪些人收藏（依建立時間由新到舊）
	 *
	 * @param storeId 店家 ID
	 * @return 此店家的收藏列表
	 */
	public List<Favorites> findByStoreId(Integer storeId) {
		log.info("==> [findByStoreId] called, storeId={}", storeId);
		return favoritesRepo.findAllByStores_IdAndIsActiveTrueOrderByCreatedAtDesc(storeId);
	}
}
