package com.ispan.foodmap_final.service;

import java.util.Base64;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ispan.foodmap_final.dto.member.MemberResponseDto;
import com.ispan.foodmap_final.dto.member.MemberUpdateRequestDto;
import com.ispan.foodmap_final.model.Members;
import com.ispan.foodmap_final.model.User;
import com.ispan.foodmap_final.repository.MemberRepository;
import com.ispan.foodmap_final.repository.UserRepository;

@Service
@Transactional
public class MembersService {

	@Autowired
	private MemberRepository memberRepo;

	@Autowired
	private UserRepository userRepo;

	@Autowired
	private PasswordEncoder passwordEncoder;

	/**
	 * 查詢會員基本資料（純查詢，不會異動資料庫）
	 */
	@Transactional(readOnly = true)
	public Optional<MemberResponseDto> findById(Integer memberId) {
		Optional<Members> op = memberRepo.findById(memberId);

		if (op.isPresent()) {
			Members member = op.get();
			User user = member.getUsers();

			if (user == null) {
				System.out.println("user 為 null，關聯沒有成功");
				return Optional.empty();
			}

			MemberResponseDto response = new MemberResponseDto();
			response.setMemberId(member.getMemberId());
			response.setEmail(user.getEmail());
			response.setUserType(user.getUserType());
			response.setName(member.getName());
			response.setPhone(member.getPhone());
			response.setBirthday(member.getBirthday());
			response.setGender(member.getGender());
			response.setAddress(member.getAddress());

			// byte[] → Base64 String
			if (member.getProfilePicture() != null) {
				response.setProfilePicture(Base64.getEncoder().encodeToString(member.getProfilePicture()));
			}

			return Optional.of(response);
		}
		return Optional.empty();
	}

	/**
	 * 修改會員密碼（屬於資料庫寫入操作）
	 */
	public boolean updatePassword(MemberUpdateRequestDto request) {
		Optional<Members> op = memberRepo.findById(request.getMemberId());

		if (op.isPresent()) {
			Members member = op.get();
			User user = member.getUsers();

			if (user == null || user.getPassword() == null) {
				return false; // 沒關聯到 User 或密碼是空的
			}

			// 把 DB 裡存的 byte[] → String
			String currentPasswordHash = new String(user.getPassword());

			// 驗證舊密碼是否正確
			if (!passwordEncoder.matches(request.getOldPassword(), currentPasswordHash)) {
				return false; // 舊密碼錯誤，不更新
			}

			// 舊密碼正確 → 更新新密碼
			String encodedPassword = passwordEncoder.encode(request.getPassword());
			user.setPassword(encodedPassword.getBytes());

			memberRepo.save(member); // 儲存會員資料
			return true;
		}
		return false;
	}

	/**
	 * 修改會員其他資料（電話、地址、大頭貼…）
	 */
	public boolean updateMemberInfo(MemberUpdateRequestDto request) {
		Optional<Members> op = memberRepo.findById(request.getMemberId());

		if (op.isPresent()) {
			Members member = op.get();

			// 根據需求更新
			member.setName(request.getName());
			member.setPhone(request.getPhone());
			member.setBirthday(request.getBirthday());
			member.setGender(request.getGender());
			member.setAddress(request.getAddress());

			// Base64 String → byte[]
			if (request.getProfilePicture() != null) {
				byte[] pictureBytes = Base64.getDecoder().decode(request.getProfilePicture());
				member.setProfilePicture(pictureBytes);
			}

			memberRepo.save(member);
			return true;
		}
		return false;
	}

	/**
	 * 用 userId 查詢會員資料（提供給 JWT 登入用）
	 */
	public Optional<MemberResponseDto> findByUserId(Integer userId) {
		// 直接用 userId 查會員
		Members member = memberRepo.findByUsers_UserId(userId);

		if (member != null) {
			User user = member.getUsers(); // 因為 Members 裡有 @OneToOne User
			MemberResponseDto response = new MemberResponseDto();

			response.setMemberId(member.getMemberId());
			response.setEmail(user.getEmail());
			response.setUserType(user.getUserType());
			response.setName(member.getName());
			response.setPhone(member.getPhone());
			response.setBirthday(member.getBirthday());
			response.setGender(member.getGender());
			response.setAddress(member.getAddress());

			if (member.getProfilePicture() != null) {
				response.setProfilePicture(Base64.getEncoder().encodeToString(member.getProfilePicture()));
			}

			return Optional.of(response);
		}

		return Optional.empty();
	}

	// 超管儀表板數據
	public long getTotalMembersCount() {
		return memberRepo.count();
	}

	// 把 entity 轉成 dto
	public MemberResponseDto toDto(Members member) {
		User user = member.getUsers();
		MemberResponseDto dto = new MemberResponseDto();

		dto.setMemberId(member.getMemberId());
		dto.setEmail(user.getEmail());
		dto.setUserType(user.getUserType());
		dto.setName(member.getName());
		dto.setPhone(member.getPhone());
		dto.setBirthday(member.getBirthday());
		dto.setGender(member.getGender());
		dto.setAddress(member.getAddress());

		if (member.getProfilePicture() != null) {
			dto.setProfilePicture(Base64.getEncoder().encodeToString(member.getProfilePicture()));
		}
		return dto;
	}

}
