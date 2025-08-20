package com.ispan.foodmap_final.restful;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.dto.member.MemberResponseDto;
import com.ispan.foodmap_final.dto.member.MemberUpdateRequestDto;
import com.ispan.foodmap_final.service.MembersService;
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
