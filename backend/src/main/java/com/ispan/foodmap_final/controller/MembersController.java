package com.ispan.foodmap_final.controller;

import java.util.Optional;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.dto.member.MemberResponseDto;
import com.ispan.foodmap_final.dto.member.MemberUpdateRequestDto;
import com.ispan.foodmap_final.model.Members;
import com.ispan.foodmap_final.repository.MemberRepository;
import com.ispan.foodmap_final.service.MembersService;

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

	@Autowired
	private MemberRepository memberRepo;

	/**
	 * 查詢會員基本資料
	 */
	@GetMapping("/{memberId}")
	public ResponseEntity<MemberResponseDto> getMember(@PathVariable Integer memberId) {
		Optional<MemberResponseDto> op = membersService.findById(memberId);

		if (op.isPresent()) {
			MemberResponseDto dto = op.get();
			dto.setSuccess(true);
			dto.setMessage("查詢成功");
			return ResponseEntity.ok(dto);
		} else {
			MemberResponseDto dto = new MemberResponseDto();
			dto.setSuccess(false);
			dto.setMessage("查無此會員");
			return ResponseEntity.status(404).body(dto);
		}
	}

	/**
	 * 用 userId 查詢會員（JWT）
	 */
	@GetMapping("/profile")
	public ResponseEntity<MemberResponseDto> getProfile(HttpServletRequest request) {
		JSONObject authUser = (JSONObject) request.getAttribute("authUser");
		if (authUser == null) {
			MemberResponseDto dto = new MemberResponseDto();
			dto.setSuccess(false);
			dto.setMessage("未登入");
			return ResponseEntity.status(401).body(dto);
		}

		Integer userId = authUser.getInt("userId");
		Optional<MemberResponseDto> op = membersService.findByUserId(userId);

		if (op.isPresent()) {
			MemberResponseDto dto = op.get();
			dto.setSuccess(true);
			dto.setMessage("查詢成功");
			return ResponseEntity.ok(dto);
		} else {
			MemberResponseDto dto = new MemberResponseDto();
			dto.setSuccess(false);
			dto.setMessage("找不到會員");
			return ResponseEntity.status(404).body(dto);
		}
	}

	/**
	 * 修改會員密碼
	 */
	@PutMapping("/password")
	public ResponseEntity<MemberResponseDto> updatePassword(@RequestBody MemberUpdateRequestDto request) {
		Optional<Members> op = memberRepo.findById(request.getMemberId());

		if (op.isEmpty()) {
			MemberResponseDto dto = new MemberResponseDto();
			dto.setSuccess(false);
			dto.setMessage("密碼更新失敗，會員不存在");
			return ResponseEntity.status(404).body(dto);
		}

		boolean updated = membersService.updatePassword(request);
		if (!updated) {
			MemberResponseDto dto = new MemberResponseDto();
			dto.setSuccess(false);
			dto.setMessage("舊密碼錯誤，請重新輸入");
			return ResponseEntity.badRequest().body(dto);
		}

		MemberResponseDto dto = new MemberResponseDto();
		dto.setSuccess(true);
		dto.setMessage("密碼更新成功");
		return ResponseEntity.ok(dto);
	}

	/**
	 * 修改會員個人資料
	 */
	@PutMapping("/info")
	public ResponseEntity<MemberResponseDto> updateMemberInfo(@RequestBody MemberUpdateRequestDto request) {
		boolean updated = membersService.updateMemberInfo(request);

		if (updated) {
			MemberResponseDto dto = new MemberResponseDto();
			dto.setSuccess(true);
			dto.setMessage("會員資料更新成功");
			return ResponseEntity.ok(dto);
		} else {
			MemberResponseDto dto = new MemberResponseDto();
			dto.setSuccess(false);
			dto.setMessage("會員資料更新失敗，會員不存在");
			return ResponseEntity.badRequest().body(dto);
		}
	}

	/**
	 * 測試用 API
	 */
	@GetMapping("/testGetByUserId")
	public ResponseEntity<MemberResponseDto> getMemberByUserId(@RequestParam Integer userId) {
		Optional<MemberResponseDto> op = membersService.findByUserId(userId);

		if (op.isPresent()) {
			MemberResponseDto dto = op.get();
			dto.setSuccess(true);
			dto.setMessage("查詢成功");
			return ResponseEntity.ok(dto);
		} else {
			MemberResponseDto dto = new MemberResponseDto();
			dto.setSuccess(false);
			dto.setMessage("查無對應會員");
			return ResponseEntity.status(404).body(dto);
		}
	}
}
