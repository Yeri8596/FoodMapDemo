package com.ispan.foodmap_final.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.dto.store.StoresDto;
import com.ispan.foodmap_final.service.MembersService;
import com.ispan.foodmap_final.service.StoresService;
import com.ispan.foodmap_final.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/superadmin") // 所有超級後台的 API 都以此為前綴
@Tag(name="超級管理員儀表板", description="管理員的數據統計 API")
public class SuperAdminController {
	
	@Autowired
	private StoresService storesService;
	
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
	
//	@GetMapping("/GET/dashboard/members/summary")
//    @Operation(summary = "獲取總覽儀表板的摘要數據")
//    public Map<String, Long> getDashboardMembersSummary() {
//        
//        long totalMembers = membersService.getTotalMembersCount();
//        
//        return Map.of(
//            "totalMembers", totalMembers
//            // "totalUsers", totalUsers 
//        );
//    }
	
	@GetMapping("/GET/dashboard/users/summary")
    @Operation(summary = "獲取總覽儀表板的摘要數據")
    public Map<String, Long> getDashboardUsersSummary() {
        
        long totalUsers = userService.getTotalUsersCount();
        
        return Map.of(
            "totalUsers", totalUsers
            // "totalUsers", totalUsers 
        );
    }
	
//	user查詢
	
	@GetMapping("/userSearch/ByEmail")
	@Operation(summary = "Email查詢使用者帳戶" ,description = "根據Email尋找店家")
	public String   findUserByEmail (String userId) {
	
	
		return null;
	
	}
}
