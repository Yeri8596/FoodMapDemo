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

import com.ispan.foodmap_final.dto.reservation.ReservationResponseDto;
import com.ispan.foodmap_final.model.Members;
import com.ispan.foodmap_final.model.Reservations;
import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.repository.MemberRepository;
import com.ispan.foodmap_final.repository.ReservationRepository;
import com.ispan.foodmap_final.repository.StoresRepository;

@Service
@Transactional
public class ReservationService {

	@Autowired
	private ReservationRepository reservationRepo;

	@Autowired
	private StoresRepository storesRepo;

	@Autowired
	private MemberRepository memberRepo;

	/**
	 * 新增一筆訂位，並且建立與會員（Members）與店家（Stores）的關聯
	 *
	 * @param memberId 會員 ID（外鍵）
	 * @param storeId  店家 ID（外鍵）
	 * @param time     訂位時間（yyyy-MM-dd HH:mm:ss）
	 * @param people   訂位人數（>=1） * @param status 訂位狀態（可為 null，若沒給預設為 PENDING）
	 * @param note     備註（可為 null）
	 * @return 儲存完成的 Reservations 物件；若關聯不存在或時段衝突，回傳 null（或改為拋例外）
	 */
	public Reservations addReservation(Integer memberId, Integer storeId, Date time, Integer people, String note,
			String status) {

		Members member = memberRepo.findById(memberId).orElse(null);
		Stores store = storesRepo.findById(storeId).orElse(null);

		// 讀取關聯
		if (member == null || store == null) {
			return null;
		}

		// 基本檢查
		if (time == null || people == null || people.intValue() < 1) {
			return null;
		}

		// 防重複（同店、同時間已有人訂）
		boolean repeat = reservationRepo.existsByStoreIdAndReservationTime(storeId, time);

		if (repeat) {
			return null;
		}

		Reservations reservations = new Reservations();
		reservations.setMember(member);
		reservations.setStore(store);
		reservations.setReservationTime(time);
		reservations.setReservationPeople(people);
		reservations.setReservationNote(note);
		reservations.setReservationStatus(status != null ? status : "待確認");
		reservations.setCreatedTime(new Date());

		return reservationRepo.save(reservations);
	}

	/**
	 * 查詢單筆訂位
	 *
	 * @param id 訂位 ID（主鍵）
	 * @return Optional 包裹的 Reservations 物件（可能存在也可能不存在）
	 */
	@Transactional(readOnly = true)
	public Optional<Reservations> findById(Integer id) {
		return reservationRepo.findById(id);
	}

	/**
	 * 更新訂位（人數、備註、時間）
	 *
	 * @param reservationId 要更新的訂位 ID
	 * @param people        新人數（可為 null 表示不變）
	 * @param note          新備註（可為 null 表示不變）
	 * @param newTime       新時間（可為 null 表示不變）
	 * @param newStatus     新狀態（可為 null 表示不改）
	 * @return 更新後的 Reservations（包在 Optional 中）
	 */
	public Optional<Reservations> updateReservation(Integer reservationId, Integer people, String note, Date newTime,
			String newStatus) {
		// 先查資料是否存在
		Optional<Reservations> op = reservationRepo.findById(reservationId);

		if (op.isPresent()) {
			Reservations reservations = op.get();

			// 只更新有傳值的欄位
			if (people != null && people.intValue() >= 1) {
				reservations.setReservationPeople(people);
			}

			if (note != null) {
				reservations.setReservationNote(note);
			}

			// 同店、同時刻、防與他人衝突（若新時間等於原時間則視為不衝突）
			if (newTime != null) {
				boolean conflict = reservationRepo.existsByStoreIdAndReservationTime(reservations.getStore().getId(),
						newTime);// 別人有沒有在這個時間點訂過這家店
				boolean same = newTime.equals(reservations.getReservationTime());// 新時間是不是跟自己原來的時間一樣

				if (conflict && !same) {
					return Optional.empty();// 新時段已被預約
				}
				reservations.setReservationTime(newTime);
			}

			if (newStatus != null) {
				reservations.setReservationStatus(newStatus);
			}
			// 儲存並回傳最新資料
			return Optional.of(reservationRepo.save(reservations));
		}
		// 沒找到資料 → 回傳空的 Optional
		return Optional.empty();
	}

	/**
	 * 將訂位狀態改為「已訂位」
	 */
	public Optional<Reservations> confirm(Integer reservationId, Integer storeId) {
		Optional<Reservations> op = reservationRepo.findById(reservationId);
		if (op.isPresent()) {
			Reservations reservations = op.get();

			// 驗證此訂位的 storeId 是否符合
			Integer reservationStoreId = reservations.getStore().getId();
			if (!reservationStoreId.equals(storeId)) {
				return Optional.empty();
			}
			reservations.setReservationStatus("已訂位");
			
			return Optional.of(reservationRepo.save(reservations));
		}
		return Optional.empty();
	}

	/**
	 * 將訂位狀態改為「取消訂位」
	 */
	public Optional<Reservations> cancel(Integer reservationId, Integer storeId) {
		Optional<Reservations> op = reservationRepo.findById(reservationId);
		if (op.isPresent()) {
			Reservations reservations = op.get();

			// 驗證該訂位是否屬於此店家
			Integer reservationStoreId = reservations.getStore().getId();
			if (!reservationStoreId.equals(storeId)) {
				return Optional.empty();
			}
			reservations.setReservationStatus("取消訂位");
			
			return Optional.of(reservationRepo.save(reservations));
		}
		return Optional.empty();
	}

	/**
	 * 刪除訂位
	 */
	public void deleteById(Integer id) {
		reservationRepo.deleteById(id);
	}

	/**
	 * 會員的所有訂位（新到舊）
	 */
	@Transactional(readOnly = true)
	public List<Reservations> findByMemberId(Integer memberId) {
		return reservationRepo.findByMember_MemberIdOrderByCreatedTimeDesc(memberId);
	}

	/**
	 * 店家的所有訂位（依「訂位時間」新到舊）
	 */
	@Transactional(readOnly = true)
	public List<Reservations> findByStoreId(Integer storeId) {
		return reservationRepo.findByStoreIdOrderByReservationTimeDesc(storeId);
	}

	/**
	 * 店家某段時間內的訂位（由早到晚）
	 */
	@Transactional(readOnly = true)
	public List<Reservations> findByStoreBetween(Integer storeId, Date start, Date end) {
		return reservationRepo.findByStoreIdAndReservationTimeBetweenOrderByReservationTimeAsc(storeId, start, end);
	}

	/**
	 * 店家依狀態查訂位（待確認 / 已訂位 / 取消訂位）
	 */
	@Transactional(readOnly = true)
	public List<Reservations> findByStoreAndStatus(Integer storeId, String status) {
		return reservationRepo.findByStoreIdAndReservationStatus(storeId, status);
	}

	/**
	 * 最新一筆訂位（用建立時間排序）
	 */
	@Transactional(readOnly = true)
	public Reservations findLatestReservation() {
		Pageable pageable = PageRequest.of(0, 1, Sort.Direction.DESC, "createdTime");

		Page<Reservations> page = reservationRepo.findAll(pageable);
		List<Reservations> list = page.getContent();

		return list.isEmpty() ? null : list.get(0);
	}

	/**
	 * 分頁查詢訂位（每頁 5 筆，按訂位時間由新到舊）
	 */
	public Page<Reservations> findByPage(Integer pageNumber) {
		Pageable pageable = PageRequest.of(pageNumber - 1, 5, Sort.Direction.DESC, "reservationTime");
		return reservationRepo.findAll(pageable);
	}

	/**
	 * 查某會員最新一筆訂位（依建立時間排序）
	 */
	@Transactional(readOnly = true)
	public Reservations findLatestReservationByMember(Integer memberId) {
		return reservationRepo.findTopByMember_MemberIdOrderByCreatedTimeDesc(memberId).orElse(null);
	}

	/**
	 * 分頁查詢某位會員的訂位紀錄（依建立時間排序）
	 */
	@Transactional(readOnly = true)
	public Page<ReservationResponseDto> findByMemberId(Integer memberId, int page, int size) {
		// 建立分頁條件（第幾頁、每頁幾筆、排序欄位）
		Pageable pageable = PageRequest.of(page, size, Sort.by("createdTime").descending());

		// 查詢分頁結果
		Page<Reservations> reservationsPage = reservationRepo.findByMember_MemberId(memberId, pageable);

		// 將 entity 轉換成 DTO（支援 map）
		return reservationsPage.map(reservation -> toDto(reservation));
	}

	// 把 entity 轉成 dto
	public ReservationResponseDto toDto(Reservations reservation) {
		ReservationResponseDto dto = new ReservationResponseDto();

		dto.setReservationId(reservation.getReservationId());
		dto.setMemberId(reservation.getMember().getMemberId());
		dto.setStoreId(reservation.getStore().getId());
		dto.setStoreName(reservation.getStore().getName());
		dto.setMemberName(reservation.getMember().getName());
		dto.setReservationTime(reservation.getReservationTime());
		dto.setReservationPeople(reservation.getReservationPeople());
		dto.setReservationNote(reservation.getReservationNote());
		dto.setReservationStatus(reservation.getReservationStatus());
		dto.setCreatedTime(reservation.getCreatedTime());

		return dto;
	}

}
