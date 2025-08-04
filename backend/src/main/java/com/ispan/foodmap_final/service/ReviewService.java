package com.ispan.foodmap_final.service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ispan.foodmap_final.model.Members;
import com.ispan.foodmap_final.model.Reviews;
import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.repository.MemberRepository;
import com.ispan.foodmap_final.repository.ReviewsRepository;
import com.ispan.foodmap_final.repository.StoresRepository;

@Service
public class ReviewService {

	@Autowired
	private ReviewsRepository reviewsRepo;

	@Autowired
	private StoresRepository storesRepo;

	@Autowired
	private MemberRepository memberRepo;

	// 新增留言（含 member 與 store 關聯）
	public Reviews addReview(Integer memberId, Integer storeId, Integer rating, String content) {
		Members member = memberRepo.findById(memberId).orElse(null);
		Stores store = storesRepo.findById(storeId).orElse(null);

		if (member == null || store == null) {
			return null; // 或拋例外
		}

		Reviews review = new Reviews();
		review.setMembers(member);
		review.setStores(store);
		review.setRating(rating);
		review.setContent(content);
		review.setCreatedAt(new Date());

		return reviewsRepo.save(review);
	}

	// 查單筆
	public Optional<Reviews> findById(Integer id) {
		return reviewsRepo.findById(id);
	}

	// 更新留言內容與評分
	@Transactional
	public Optional<Reviews> updateReview(Integer reviewId, Integer rating, String content) {
		Optional<Reviews> op = reviewsRepo.findById(reviewId);
		if (op.isPresent()) {
			Reviews review = op.get();
			review.setRating(rating);
			review.setContent(content);
			review.setUpdatedAt(new Date());
			return op;
		}
		return op;
	}

	// 刪除留言
	public void deleteById(Integer id) {
		reviewsRepo.deleteById(id);
	}

	// 查詢某會員的所有留言
	public List<Reviews> findByMemberId(Integer memberId) {
		return reviewsRepo.findByMember_MemberId(memberId);
	}

	// 查詢某店家的所有留言
	public List<Reviews> findByStoreId(Integer storeId) {
		return reviewsRepo.findByStore_StoreId(storeId);
	}

	// 查詢最新一筆留言
	public Reviews findLatestReview() {
		Pageable pageable = PageRequest.of(0, 1, Sort.Direction.DESC, "createdAt");
		Page<Reviews> page = reviewsRepo.findAll(pageable);
		List<Reviews> list = page.getContent();
		return list.isEmpty() ? null : list.get(0);
	}

	// 分頁查詢留言
	public Page<Reviews> findByPage(Integer pageNumber) {
		Pageable pageable = PageRequest.of(pageNumber - 1, 5, Sort.Direction.DESC, "createdAt");
		return reviewsRepo.findAll(pageable);
	}

}
