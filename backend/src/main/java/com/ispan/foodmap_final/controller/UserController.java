package com.ispan.foodmap_final.controller;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.jwt.JwtUtil;
import com.ispan.foodmap_final.model.User;
import com.ispan.foodmap_final.service.UserService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/user")
public class UserController {

	@Autowired
	private UserService userService;
	
	@Autowired
	private JwtUtil jwtUtil;
	
	@GetMapping("/login")
	public String userLogin(@RequestParam(value = "redirect", required = false) String redirect,
            Model model) {
		  
		if (redirect != null) model.addAttribute("redirect", redirect);
	
		  	return "user/userLoginView";
		
	}
	
	@PostMapping("/loginpost")
	public String login(HttpSession session, @RequestBody String json) {
		JSONObject responseJson = new JSONObject();
		// 接收資料
		JSONObject obj = new JSONObject(json);
		String email = obj.isNull("email") ? null : obj.getString("email");
		String password = obj.isNull("password") ? null : obj.getString("password");

		// 驗證資料
		if (email == null || email.length() == 0 || password == null || password.length() == 0) {
			responseJson.put("success", false);
			responseJson.put("message", "請輸入帳號與密碼");
			return responseJson.toString();
		}

		// 呼叫model
		User bean = userService.LoginUser(email, password);

		// 回傳執行結果
		if (bean == null) {
			responseJson.put("success", false);
			responseJson.put("message", "登入失敗");
		} else {
			session.setAttribute("user", bean);
			responseJson.put("success", true);
			responseJson.put("message", "登入成功");
			// JWT begin
			JSONObject subject = new JSONObject()
					.put("userId", bean.getUserId())
					.put("email", bean.getEmail());
			String token = jwtUtil.createToken(subject.toString());
			responseJson.put("token", token);
			responseJson.put("user", bean.getEmail());

			// JWT end

		}
		return responseJson.toString();
	}
		
	@GetMapping("/register") //註冊
	public String userReg() {
	
		return "/login"; //補功能	
	}
	
	@PostMapping("/registerPost")
	 public String register(@RequestBody String body, HttpSession session) {
        JSONObject obj = new JSONObject(body);
        String email    = obj.isNull("email")    ? null : obj.getString("email");
        String password = obj.isNull("password") ? null : obj.getString("password");
        String type = obj.isNull("userType") ? null : obj.getString("userType");

        JSONObject responseJson = new JSONObject();

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            responseJson.put("success", false);
            responseJson.put("message", "請輸入帳號與密碼");
            return responseJson.toString();
        }

	        // 嘗試建立使用者（已存在則回 null）
	       User bean = userService.registerUser(email, password,type);
	        if (bean == null) {
	            responseJson.put("success", false);
	            responseJson.put("message", "帳號已存在或資料不完整");
	            return responseJson.toString();
	        }
	          
	        responseJson .put("success", true);
	        responseJson .put("message", "註冊成功，請登入");
	        responseJson .put("redirect", "/login");  // 前端可依此跳頁
	        return  responseJson.toString();
	}
	
	
	
	
	
	
	@GetMapping("/userinfo") //跳轉個人頁面
	public String userInfo(HttpSession session, Model model) {
		Object loginData = session.getAttribute("LOGIN_USER");
		if (loginData == null) {
			model.addAttribute("loginFirst", "請先登入");
		    model.addAttribute("redirect", "/user/userinfo");
		    return "user/userLoginView";
		    }
		    model.addAttribute("loginUser", loginData);		
		
		return "/userInfoView"; 
		
	}
	
    // 登出
    @PostMapping("/logoutPost")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
	
    

}
