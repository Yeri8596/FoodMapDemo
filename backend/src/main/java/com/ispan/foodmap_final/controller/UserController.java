package com.ispan.foodmap_final.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.ispan.foodmap_final.service.UserService;

import jakarta.servlet.http.HttpSession;


@Controller
public class UserController {

	@Autowired
	private UserService userService;
	
	@GetMapping("/user/login")
	public String userLogin(@RequestParam(value = "redirect", required = false) String redirect,
            Model model) {
		  
		if (redirect != null) model.addAttribute("redirect", redirect);
	
		  
		  
		  
		  	return "user/userLoginView";
		
	}
	
//	@PostMapping("/user/loginPost") //送出登入
//	public String loginPost(@RequestParam String email,
//            @RequestParam String password,
//            HttpSession session,
//            Model model) {
//			
//		
//		
//		
//	return "user/info" ;
//	}
	
	
		
	@GetMapping("/user/register") //註冊
	public String userReg() {
	
		return "user/login"; //補功能
		
	}
	
	@GetMapping("/user/userinfo") //跳轉個人頁面
	public String userInfo(HttpSession session, Model model) {
		Object loginData = session.getAttribute("LOGIN_USER");
		if (loginData == null) {
			model.addAttribute("loginFirst", "請先登入");
		    model.addAttribute("redirect", "/user/userinfo");
		    return "user/userLoginView";
		    }
		    model.addAttribute("loginUser", loginData);		
		
		return "user/userInfoView"; 
		
	}
	
    // 登出
    @PostMapping("/user/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
	

}
