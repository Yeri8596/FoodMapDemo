package com.ispan.foodmap_final.controller;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.dto.member.MemberResponseDto;
import com.ispan.foodmap_final.dto.store.StoreApprovalDto;
import com.ispan.foodmap_final.dto.store.StoresDto;
import com.ispan.foodmap_final.model.Members;
import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.model.Stores.ApprovalStatus;
import com.ispan.foodmap_final.repository.MemberRepository;
import com.ispan.foodmap_final.repository.StoresRepository;
import com.ispan.foodmap_final.service.MailService;
import com.ispan.foodmap_final.service.MembersService;
import com.ispan.foodmap_final.service.StoresService;
import com.ispan.foodmap_final.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/super-admin") // 所有超級後台的 API 都以此為前綴
@Tag(name="超級管理員儀表板", description="管理員的數據統計 API")
public class SuperAdminController {
	
	@Autowired
	private StoresService storesService;
	
	@Autowired
	private StoresRepository storesRepo;
	
	@Autowired
	private MemberRepository memberRepo;
	
	@Autowired
	private MailService mailService;
	
	@Autowired
	private MembersService membersService;
	
	@Autowired
	private UserService userService;
	
	
	//數據回傳管理
	
	@GetMapping("/GET/dashboard/stores/summary")
    @Operation(summary = "獲取總覽儀表板的摘要數據")
    public Map<String, Long> getDashboardStoresSummary() {
        
        long totalStores = storesService.getTotalStoresCount();
        // long totalUsers = userService.getTotalUsersCount(); // 未來可以擴充
        
        // 使用 Map 來回傳一個結構化的 JSON 物件，方便前端取用
        return Map.of(
            "totalStores", totalStores
            // "totalUsers", totalUsers 
        );
    }
	
	@GetMapping("/GET/dashboard/members/summary")
    @Operation(summary = "獲取總覽儀表板的摘要數據")
    public Map<String, Long> getDashboardMembersSummary() {
        
        long totalMembers = membersService.getTotalMembersCount();
        
        return Map.of(
            "totalMembers", totalMembers
            // "totalUsers", totalUsers 
        );
    }
	
	@GetMapping("/GET/dashboard/users/summary")
    @Operation(summary = "獲取總覽儀表板的摘要數據")
    public Map<String, Long> getDashboardUsersSummary() {
        
        long totalUsers = userService.getTotalUsersCount();
        
        return Map.of(
            "totalUsers", totalUsers
            // "totalUsers", totalUsers 
        );
    }
	
	// 只回待審核數量
	@GetMapping("/GET/stores/pending/count")
	public Map<String, Integer> getPendingCount() {
	    int count = storesRepo.countByApprovalStatus(ApprovalStatus.Pending);
	    return Map.of("count", count);
	}

	
	
	//查看有哪些店家申請註冊
	@GetMapping("/GET/stores/pending")
	public ResponseEntity<List<StoreApprovalDto>> getPendingStores() {
		List<StoreApprovalDto> pendingStores = storesRepo.findByApprovalStatus(ApprovalStatus.Pending)
		        .stream()
		        .map(s -> new StoreApprovalDto(s.getId(), s.getName()))
		        .toList();

		    return ResponseEntity.ok(pendingStores);
	}
	
	//店家審核成功並寄信
	@PutMapping("/PUT/stores/{id}/approve")
	public ResponseEntity<String> approveStore(@PathVariable Integer id) {
	    try {
	        Stores store = storesRepo.findById(id)
	                .orElseThrow(() -> new NoSuchElementException("找不到商家"));

	        // 設定為通過審核，但暫不營業，審核通過後由店家自行去後台操作營業
	        store.setApprovalStatus(ApprovalStatus. Approved);  
	        store.setOpenStatus(false);

	        storesRepo.save(store);

	        mailService.sendApprovalEmail(store.getUser().getEmail(), store.getName());

	        return ResponseEntity.ok("商家審核通過，通知信已寄出");
	    } catch (NoSuchElementException e) {
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
	    } catch (Exception e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body("審核失敗：" + e.getMessage());
	    }
	}

	//店家審核駁回並寄信
	@PutMapping("/PUT/stores/{id}/reject")
	public ResponseEntity<String> rejectStore(@PathVariable Integer id) {
	    try {
	        Stores store = storesRepo.findById(id)
	                .orElseThrow(() -> new NoSuchElementException("找不到商家"));

	        // 駁回
	        store.setApprovalStatus(ApprovalStatus.Rejected);
	        store.setOpenStatus(false); // 駁回時一定不營業
	        storesRepo.save(store);

	       
	        mailService.sendRejectEmail(store.getUser().getEmail(), store.getName());

	        return ResponseEntity.ok("商家已駁回，通知信已寄出");
	    } catch (NoSuchElementException e) {
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
	    } catch (Exception e) {
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                .body("審核失敗：" + e.getMessage());
	    }
	}
	
	//	Member列出
	
    @GetMapping("/GET/MemberView")
    public Page<MemberResponseDto> getMembers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<Members> membersPage = memberRepo.findAll(pageable);

        // 把 Members 轉換成 MemberResponseDto
        return membersPage.map(MemberResponseDto::new);
    }
	
	//	user查詢
	
	@GetMapping("/userSearch/ByEmail")
	@Operation(summary = "Email查詢使用者帳戶" ,description = "根據Email尋找店家")
	public String   findUserByEmail (String userId) {
	
	
		return null;
	
	}
}
