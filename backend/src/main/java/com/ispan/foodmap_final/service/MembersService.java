package com.ispan.foodmap_final.service;

import java.util.Base64;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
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

			user.setPassword(request.getPassword().getBytes()); // 先不加密，明文轉 byte[]
			memberRepo.save(member); // 寫入 members（也會更新 users 資料）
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
	 * 用 email 查詢會員，回傳 MemberResponseDto（包成 Optional）
	 */
//	public Optional<MemberResponseDto> findByEmail(String email) {
//		// 1. 先找 user
//		Optional<User> op = userRepo.findByEmail(email);
//
//		if (op.isPresent()) {
//			User user = op.get();
//
//			// 2. 再用 userId 找 member
//			Members member = memberRepo.findByUsers_UserId(user.getUserId());
//
//			if (member != null) {
//				MemberResponseDto response = new MemberResponseDto();
//
//				response.setMemberId(member.getMemberId());
//				response.setEmail(user.getEmail());
//				response.setUserType(user.getUserType());
//				response.setName(member.getName());
//				response.setPhone(member.getPhone());
//				response.setBirthday(member.getBirthday());
//				response.setGender(member.getGender());
//				response.setAddress(member.getAddress());
//
//				// 頭貼轉 Base64
//				if (member.getProfilePicture() != null) {
//					response.setProfilePicture(Base64.getEncoder().encodeToString(member.getProfilePicture()));
//				}
//				return Optional.of(response);
//			}
//		}
//		return Optional.empty();
//	}
	
	public long getTotalMembersCount() {
        // 直接呼叫 JpaRepository 內建的 count() 方法
        return memberRepo.count();
    }
}
