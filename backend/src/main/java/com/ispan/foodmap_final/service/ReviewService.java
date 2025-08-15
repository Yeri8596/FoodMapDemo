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
@Transactional
public class ReviewService {

	@Autowired
	private ReviewsRepository reviewsRepo;

	@Autowired
	private StoresRepository storesRepo;

	@Autowired
	private MemberRepository memberRepo;

	/**
	 * 新增一筆留言，並且建立與會員（Members）與店家（Stores）的關聯
	 * 
	 * @param memberId 會員 ID（外鍵）
	 * @param storeId  店家 ID（外鍵）
	 * @param rating   評分（1~5）
	 * @param content  留言內容
	 * @return 儲存完成的 Reviews 物件（包含自動生成的主鍵與時間）
	 */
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

	/**
	 * 查詢單筆留言
	 * 
	 * @param id 留言 ID（主鍵）
	 * @return Optional 包裹的 Reviews 物件（可能存在也可能不存在）
	 */
	@Transactional(readOnly = true)
	public Optional<Reviews> findById(Integer id) {
		return reviewsRepo.findById(id);
	}

	/**
	 * 更新留言內容與評分
	 * 
	 * @param reviewId 要更新的留言 ID
	 * @param rating   新評分
	 * @param content  新內容
	 * @return 更新後的 Reviews（包在 Optional 中）
	 */
	@Transactional
	public Optional<Reviews> updateReview(Integer reviewId, Integer rating, String content) {
		// 先查詢留言是否存在
		Optional<Reviews> op = reviewsRepo.findById(reviewId);

		if (op.isPresent()) {
			Reviews review = op.get();

			// 只更新有傳值的欄位，避免覆蓋成 null
			if (rating != null) {
				review.setRating(rating);
			}

			if (content != null) {
				review.setContent(content);
			}
			review.setUpdatedAt(new Date());

			// 立刻存回資料庫，並回傳最新的資料
			return Optional.of(reviewsRepo.save(review));
		}
		// 沒找到資料 → 回傳空的 Optional
		return Optional.empty();
	}

	/**
	 * 刪除留言
	 * 
	 * @param id 留言 ID
	 */
	public void deleteById(Integer id) {
		reviewsRepo.deleteById(id);
	}

	/**
	 * 查詢某會員的所有留言
	 * 
	 * @param memberId 會員 ID
	 * @return 該會員的所有留言列表
	 */
	@Transactional(readOnly = true)
	public List<Reviews> findByMemberId(Integer memberId) {
		return reviewsRepo.findByMembers_MemberId(memberId);
	}

	/**
	 * 查詢某店家的所有留言
	 * 
	 * @param storeId 店家 ID
	 * @return 該店家的所有留言列表
	 */
	@Transactional(readOnly = true)
	public List<Reviews> findByStoreId(Integer storeId) {
		return reviewsRepo.findByStores_Id(storeId);
	}

	/**
	 * 查詢最新一筆留言（按建立時間排序）
	 * 
	 * @return 最新的 Reviews 物件，若沒有資料則回 null
	 */
	@Transactional(readOnly = true)
	public Reviews findLatestReview() {
		Pageable pageable = PageRequest.of(0, 1, Sort.Direction.DESC, "createdAt");

		// 使用分頁查詢（只取 1 筆最新的）
		Page<Reviews> page = reviewsRepo.findAll(pageable);
		List<Reviews> list = page.getContent();

		return list.isEmpty() ? null : list.get(0);
	}

	/**
	 * 分頁查詢留言（每頁固定 5 筆，按建立時間由新到舊排序）
	 * 
	 * @param pageNumber 頁碼（從 1 開始）
	 * @return 分頁物件 Page<Reviews>
	 */
	@Transactional(readOnly = true)
	public Page<Reviews> findByPage(Integer pageNumber) {
		Pageable pageable = PageRequest.of(pageNumber - 1, 5, Sort.Direction.DESC, "createdAt");

		return reviewsRepo.findAll(pageable);
	}

}
