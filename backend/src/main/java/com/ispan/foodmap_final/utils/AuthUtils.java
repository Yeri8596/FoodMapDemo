package com.ispan.foodmap_final.utils;

public class AuthUtils {
	
	public static Integer getCurrentStoreId() {
		
		return 80; // 模擬登入的店家 ID

	}
}


//public static Integer getCurrentStoreId() { 未來整合JWT時才可以使用
//    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//    if (auth != null && auth.getPrincipal() instanceof CustomUserDetails) {
//        return ((CustomUserDetails) auth.getPrincipal()).getStoreId();
//    }
//    return null;
//}