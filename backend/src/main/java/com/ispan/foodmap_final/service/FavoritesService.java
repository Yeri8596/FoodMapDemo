package com.ispan.foodmap_final.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ispan.foodmap_final.model.Favorites;
import com.ispan.foodmap_final.model.Members;
import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.repository.FavoritesRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FavoritesService {

	private final FavoritesRepository favoritesRepository;

	@Transactional(readOnly = true)
	public List<Favorites> listByMember(Integer memberId) {
		return favoritesRepository.findByMembers_MemberId(memberId);
	}

	@Transactional(readOnly = true)
	public List<Favorites> listByStore(Integer storeId) {
		return favoritesRepository.findByStores_StoreId(storeId);
	}

	@Transactional
	public Favorites add(Integer memberId, Integer storeId) {
		Members m = new Members();
		m.setMemberId(memberId);

		Stores s = new Stores();
		s.setId(storeId);

		boolean exists = favoritesRepository.existsByMembersAndStores(m, s);
		if (exists) {
			// 已存在，直接回傳現有資料
			Optional<Favorites> opt = favoritesRepository.findByMembersAndStores(m, s);
			return opt.orElseGet(() -> {
				Favorites f = new Favorites();
				f.setMembers(m);
				f.setStores(s);
				f.setCreatedAt(new Date());
				return favoritesRepository.save(f);
			});
		}

		Favorites favorite = new Favorites();
		favorite.setMembers(m);
		favorite.setStores(s);
		favorite.setCreatedAt(new Date());
		return favoritesRepository.save(favorite);
	}

	@Transactional
	public boolean remove(Integer memberId, Integer storeId) {
		Members m = new Members();
		m.setMemberId(memberId);

		Stores s = new Stores();
		s.setId(storeId);

		long affected = favoritesRepository.deleteByMembersAndStores(m, s);
		return affected > 0;
	}

	@Transactional
	public boolean toggle(Integer memberId, Integer storeId) {
		Members m = new Members();
		m.setMemberId(memberId);
		Stores s = new Stores();
		s.setId(storeId);

		Optional<Favorites> existed = favoritesRepository.findByMembersAndStores(m, s);
		if (existed.isPresent()) {
			favoritesRepository.delete(existed.get());
			return false; // 刪除 -> 目前「未收藏」
		} else {
			Favorites f = new Favorites();
			f.setMembers(m);
			f.setStores(s);
			f.setCreatedAt(new Date());
			favoritesRepository.save(f);
			return true; // 新增 -> 目前「已收藏」
		}
	}
}
