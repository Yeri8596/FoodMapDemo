package com.ispan.foodmap_final.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.hashids.Hashids;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ispan.foodmap_final.dto.review.MemberReviewResponseDto;
import com.ispan.foodmap_final.dto.review.ReviewResponseDto;
import com.ispan.foodmap_final.dto.review.StoreReviewSummaryDto;
import com.ispan.foodmap_final.model.Members;
import com.ispan.foodmap_final.model.Orders;
import com.ispan.foodmap_final.model.Reviews;
import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.repository.MemberRepository;
import com.ispan.foodmap_final.repository.OrdersRepositoy;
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

	@Autowired
	private OrdersRepositoy ordersRepo;

	@Autowired
	private Hashids hashids;

	/**
	 * 新增一筆留言，並且建立與會員（Members）與店家（Stores）的關聯
	 * 
	 * @param memberId 會員 ID（外鍵）
	 * @param storeId  店家 ID（外鍵）
	 * @param hashId   前端傳來的加鹽後 orderId（例如：a3E4pZ）
	 * @param rating   評分（1~5）
	 * @param content  留言內容
	 * @return 儲存完成的 Reviews 物件（包含自動生成的主鍵與時間）
	 * 
	 */
	public Reviews addReview(Integer memberId, Integer storeId, String hashId, Integer rating, String content) {
		// 取得會員與店家實體
		Members member = memberRepo.findById(memberId).orElse(null);
		Stores store = storesRepo.findById(storeId).orElse(null);

		// 若會員或店家不存在，則無法留言
		if (member == null || store == null) {
			return null;
		}

		// 解碼加鹽的 hashId → 取得原始 orderId（整數）
		long[] decodeLongIds = hashids.decode(hashId);
		Integer orderId = null;
		if (decodeLongIds.length > 0) {
			orderId = (int) decodeLongIds[0];
		} else {
			return null;
		}

		// 根據解碼後的 orderId 查詢訂單
		Orders order = ordersRepo.findById(orderId).orElse(null);
		if (order == null) {
			return null;
		}

		// 檢查：訂單是否屬於該會員
		if (!order.getMembers().getMemberId().equals(memberId)) {
			return null;
		}

		// 檢查：訂單是否屬於該店家
		if (!order.getStores().getId().equals(storeId)) {
			return null;
		}

		// 檢查：訂單是否為「已完成」狀態，未完成不能留言
		if (order.getStatus() != Orders.orderStatus.Completed) {
			return null;
		}

		// 檢查：是否已經對該筆訂單留言過（每筆訂單僅限留言一次）
		if (reviewsRepo.existsByOrder_Id(orderId)) {
			return null;
		}

		// 建立新的 Reviews 物件
		Reviews review = new Reviews();
		review.setMembers(member);
		review.setStores(store);
		review.setOrder(order);
		review.setRating(rating);
		review.setContent(content);
		review.setCreatedAt(new Date());

		// 儲存評論到資料庫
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
	 * 查詢某會員的所有留言（會員中心用）
	 * 
	 * @param memberId 會員 ID
	 * @param page     第幾頁（從 0 開始）
	 * @param size     每頁要幾筆
	 * @return Page<MemberReviewResponseDto> 分頁後的評論資料
	 */
	@Transactional(readOnly = true)
	public Page<MemberReviewResponseDto> findByMemberId(Integer memberId, int page, int size) {
		// 先定義排序條件：依建立時間新到舊
		Sort sortByCreatedAt = Sort.by(Sort.Direction.DESC, "createdAt");

		// 再建立分頁物件，帶上排序
		Pageable pageable = PageRequest.of(page, size, sortByCreatedAt);

		// 查詢該會員的評論（只取 isActive = true 的）
		Page<Reviews> reviewPage = reviewsRepo.findByMembers_MemberId(memberId, pageable);

		// 建立 DTO 清單
		List<MemberReviewResponseDto> list = new ArrayList<>();

		// 用 for 迴圈逐一轉換
		for (Reviews r : reviewPage.getContent()) {
			MemberReviewResponseDto response = new MemberReviewResponseDto();

			response.setReviewId(r.getReviewId());
			response.setStoreName(r.getStores().getName());
			response.setRating(r.getRating());
			response.setContent(r.getContent());
			response.setCreatedAt(r.getCreatedAt());
			response.setReply(r.getReply());
			response.setDeleted(!r.getIsActive());

			list.add(response);
		}

		// 包裝成 Page，保留分頁資訊
		return new PageImpl<>(list, pageable, reviewPage.getTotalElements());
	}

	/**
	 * 查詢某店家的評論（支援分頁 + 排序）
	 *
	 * <p>
	 * 此方法用於店家前台，依照傳入的排序方式（熱門、最新、最高、最低），來決定要用什麼欄位進行排序，最後再轉換成 ReviewResponseDto
	 * 回傳給前端。
	 * </p>
	 *
	 * @param storeId 店家 ID
	 * @param page    第幾頁（從 0 開始）
	 * @param size    每頁要幾筆資料
	 * @param sort    排序方式（"hot"、"new"、"high"、"low"）
	 * @return Page<ReviewResponseDto> 包含分頁資訊與評論清單
	 */
	@Transactional(readOnly = true)
	public Page<ReviewResponseDto> findByStoreId(Integer storeId, int page, int size, String sort) {
		Sort s;

		// 熱門（預設）：按讚數多 → 時間新
		if (sort == null || "hot".equals(sort)) {
			Sort sortByLikes = Sort.by(Sort.Direction.DESC, "likesCount");
			Sort sortByCreatedAt = Sort.by(Sort.Direction.DESC, "createdAt");
			s = sortByLikes.and(sortByCreatedAt);
		}

		// 最新：只依建立時間新到舊
		else if ("new".equals(sort)) {
			s = Sort.by(Sort.Direction.DESC, "createdAt");
		}

		// 評分最高：評分高到低 → 時間新
		else if ("high".equals(sort)) {
			Sort sortByRating = Sort.by(Sort.Direction.DESC, "rating");
			Sort sortByCreatedAt = Sort.by(Sort.Direction.DESC, "createdAt");
			s = sortByRating.and(sortByCreatedAt);
		}

		// 評分最低：評分低到高 → 時間新
		else if ("low".equals(sort)) {
			Sort sortByRating = Sort.by(Sort.Direction.ASC, "rating"); // 評分低到高
			Sort sortByCreatedAt = Sort.by(Sort.Direction.DESC, "createdAt");
			s = sortByRating.and(sortByCreatedAt);
		}

		// 其他未知情況，保險起見也用熱門排序
		else {
			Sort sortByLikes = Sort.by(Sort.Direction.DESC, "likesCount");
			Sort sortByCreatedAt = Sort.by(Sort.Direction.DESC, "createdAt");
			s = sortByLikes.and(sortByCreatedAt);
		}

		// 建立分頁條件
		Pageable pageable = PageRequest.of(page, size, s);

		// 撈出資料
		Page<Reviews> reviewPage = reviewsRepo.findByStores_IdAndIsActiveTrue(storeId, pageable);

		// 轉換成 DTO
		List<ReviewResponseDto> list = new ArrayList<>();

		for (Reviews r : reviewPage.getContent()) {
			ReviewResponseDto response = new ReviewResponseDto();

			response.setReviewId(r.getReviewId());
			response.setUserName(r.getMembers().getName());
			response.setRating(r.getRating());
			response.setContent(r.getContent());
			response.setCreatedAt(r.getCreatedAt());
			response.setLikesCount(r.getLikesCount());
			response.setReply(r.getReply());

			list.add(response);
		}
		// 把 DTO 清單、分頁設定、總筆數組合起來，回傳一個完整的分頁物件 Page<ReviewResponseDto> 給前端
		return new PageImpl<>(list, pageable, reviewPage.getTotalElements());
	}

	/**
	 * 查詢最新一筆留言（按建立時間排序）
	 * 
	 * @return 最新的 Reviews 物件，若沒有資料則回 null
	 */
	@Transactional(readOnly = true)
	public ReviewResponseDto findLatestReview() {
		// 先定義排序條件：依建立時間新到舊
		Sort sortByCreatedAt = Sort.by(Sort.Direction.DESC, "createdAt");

		// 再建立分頁物件，只取第 1 筆
		Pageable pageable = PageRequest.of(0, 1, sortByCreatedAt);

		// 從資料庫查詢
		Page<Reviews> page = reviewsRepo.findAll(pageable);
		List<Reviews> list = page.getContent();

		if (list.isEmpty()) {
			return null;
		}

		// 轉換成 DTO
		Reviews r = list.get(0);
		ReviewResponseDto response = new ReviewResponseDto();
		response.setReviewId(r.getReviewId());
		response.setUserName(r.getMembers().getName());
		response.setRating(r.getRating());
		response.setContent(r.getContent());
		response.setCreatedAt(r.getCreatedAt());
		response.setLikesCount(r.getLikesCount());
		response.setReply(r.getReply());

		return response;
	}

	/**
	 * 分頁查詢留言（每頁固定 5 筆，按建立時間由新到舊排序）
	 * 
	 * @param pageNumber 頁碼（從 1 開始）
	 * @return 分頁物件 Page<Reviews>
	 */
	@Transactional(readOnly = true)
	public Page<ReviewResponseDto> findByPage(Integer pageNumber) {
		// 先定義排序條件：依建立時間新到舊
		Sort sortByCreatedAt = Sort.by(Sort.Direction.DESC, "createdAt");

		// 再建立分頁物件
		Pageable pageable = PageRequest.of(pageNumber - 1, 5, sortByCreatedAt);

		// 查詢資料
		Page<Reviews> reviewPage = reviewsRepo.findAll(pageable);

		// 建立 DTO 清單
		List<ReviewResponseDto> list = new ArrayList<>();

		for (Reviews r : reviewPage.getContent()) {
			ReviewResponseDto reponse = new ReviewResponseDto();
			reponse.setReviewId(r.getReviewId());
			reponse.setUserName(r.getMembers().getName());
			reponse.setRating(r.getRating());
			reponse.setContent(r.getContent());
			reponse.setCreatedAt(r.getCreatedAt());
			reponse.setLikesCount(r.getLikesCount());
			list.add(reponse);
		}

		// 包裝成 Page 回傳
		return new PageImpl<>(list, pageable, reviewPage.getTotalElements());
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
	 * 軟刪除留言（把 isActive 設為 false）
	 * 
	 * @param id 留言 ID
	 */
	@Transactional
	public boolean deleteById(Integer id) {
		Optional<Reviews> op = reviewsRepo.findById(id);

		if (op.isPresent()) {
			Reviews review = op.get();
			review.setIsActive(false);
			reviewsRepo.save(review);
			return true;
		}
		return false;
	}

	/**
	 * 查詢某店家的平均評分
	 *
	 * <p>
	 * 此方法會計算指定店家所有有效留言（isActive = true）的平均評分，若該店家目前沒有任何評分，則回傳 0.0。
	 * </p>
	 *
	 * @param storeId 店家 ID
	 * @return 平均評分（小數點一位，例如 4.8；若無評分則回傳 0.0）
	 */
	@Transactional(readOnly = true)
	public double getAverageRating(Integer storeId) {
		Double avg = reviewsRepo.findAverageRatingByStoreId(storeId);
		// 如果沒有評論，avg 會是 null → 回傳 0.0
		return avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
	}

	/*
	 * 店家回覆評論
	 */
	@Transactional
	public boolean replyReview(Integer reviewId, String reply) {
		Optional<Reviews> optional = reviewsRepo.findById(reviewId);
		if (optional.isPresent()) {
			Reviews review = optional.get();
			review.setReply(reply);
			review.setUpdatedAt(new Date());
			reviewsRepo.save(review);
			return true;
		}
		return false;
	}

	/**
	 * 查詢某店家：有效留言數 + 平均評分
	 */
	@Transactional(readOnly = true)
	public StoreReviewSummaryDto getReviewSummaryByStore(Integer storeId) {
		Double avg = reviewsRepo.findAverageRatingByStoreId(storeId);
		Long count = reviewsRepo.countActiveReviewsByStoreId(storeId);

		StoreReviewSummaryDto dto = new StoreReviewSummaryDto();
		dto.setAverageRating(avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0);
		dto.setActiveReviewCount(count != null ? count : 0L);

		return dto;
	}

	// 把 entity 轉成 dto
	public ReviewResponseDto toDto(Reviews review) {
		ReviewResponseDto dto = new ReviewResponseDto();

		dto.setReviewId(review.getReviewId());
		dto.setUserName(review.getMembers().getName());
		dto.setRating(review.getRating());
		dto.setContent(review.getContent());
		dto.setCreatedAt(review.getCreatedAt());
		dto.setLikesCount(review.getLikesCount());
		dto.setReply(review.getReply());

		return dto;
	}

}
