package com.ispan.foodmap_final.controller;

import java.util.Map;
import java.util.Optional;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.dto.member.MemberResponseDto;
import com.ispan.foodmap_final.dto.member.MemberUpdateRequestDto;
import com.ispan.foodmap_final.model.User;
import com.ispan.foodmap_final.service.MembersService;
import com.ispan.foodmap_final.service.UserService;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/members")
public class MembersController {

	@Autowired
	private MembersService membersService;

	/**
	 * 查詢會員基本資料（不含密碼）
	 */
	@GetMapping("/{memberId}")
	public ResponseEntity<MemberResponseDto> getMember(@PathVariable Integer memberId) {

		Optional<MemberResponseDto> op = membersService.findById(memberId);

		if (op.isPresent()) {
			return ResponseEntity.ok(op.get());
		} else {
			return ResponseEntity.notFound().build();
		}
	}

	/**
	 * 用 email 去找對應會員回傳會員的基本資料（不含密碼）
	 */
//	@GetMapping("/profile")
//	public ResponseEntity<MemberResponseDto> getProfile(HttpServletRequest request) {
//		// 1. 從 Interceptor 中取得 authUser
//		JSONObject authUser = (JSONObject) request.getAttribute("authUser");
//		if (authUser == null) {
//			return ResponseEntity.status(401).build(); // 未登入
//		}
//
//		// 2. 從 authUser 拿 email → 查詢會員資料
//		String email = authUser.getString("email");
//		Optional<MemberResponseDto> optionalDto = membersService.findByEmail(email);
//
//		if (optionalDto.isEmpty()) {
//			return ResponseEntity.status(404).build(); // 找不到會員
//		}
//
//		// 3. 成功 → 直接回 DTO，不包任何東西
//		return ResponseEntity.ok(optionalDto.get());
//	}

	/**
	 * 修改會員密碼
	 */
	@PutMapping("/password")
	public ResponseEntity<String> updatePassword(@RequestBody MemberUpdateRequestDto request) {
		boolean updated = membersService.updatePassword(request);

		if (updated) {
			return ResponseEntity.ok("密碼更新成功");
		} else {
			return ResponseEntity.badRequest().body("密碼更新失敗，會員不存在");
		}
	}

	/**
	 * 修改會員個人資料（姓名、電話、地址、大頭貼等）
	 */
	@PutMapping("/info")
	public ResponseEntity<String> updateMemberInfo(@RequestBody MemberUpdateRequestDto request) {
		boolean updated = membersService.updateMemberInfo(request);

		if (updated) {
			return ResponseEntity.ok("會員資料更新成功");
		} else {
			return ResponseEntity.badRequest().body("會員資料更新失敗，會員不存在");
		}
	}

}
