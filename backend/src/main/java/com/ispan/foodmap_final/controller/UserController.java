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

import com.ispan.foodmap_final.model.User;
import com.ispan.foodmap_final.repository.MemberRepository;
import com.ispan.foodmap_final.repository.StoresRepository;
import com.ispan.foodmap_final.service.MembersService;
import com.ispan.foodmap_final.service.StoresService;
import com.ispan.foodmap_final.service.UserService;
import com.ispan.foodmap_final.utils.JwtUtil;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {

    private final StoresService storesService;

	@Autowired
	private UserService userService;
	
	@Autowired
	private JwtUtil jwtUtil;
	
	private final StoresRepository storeRepo;
	
	private final MemberRepository memberRepo;


//	private User user;
	
	@GetMapping("/login")
	public String userLogin(@RequestParam(value = "redirect", required = false) String redirect,
            Model model) {
		  
		if (redirect != null) model.addAttribute("redirect", redirect);
	
		  	return "login/UserLogin";
		
	}
	
	@PostMapping("/loginPost")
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
//		UserService member = userService.findMemberByUserId(null, null)

		
		// 回傳執行結果
		if (bean == null) {
			responseJson.put("success", false);
			responseJson.put("message", "登入失敗");
		} else {
			session.setAttribute("user", bean);
			responseJson.put("success", true);
			responseJson.put("message", "登入成功");
			// JWT begin
			
			//取得身分
			String userType = bean.getUserType();
			
			
			
//			寫入JWT 物件
			JSONObject subject = new JSONObject()
					.put("email",bean.getEmail())
					.put("userId", bean.getUserId())
					.put("userType", bean.getUserType());

			Object relatedId = null;
//			條件判斷 依身分組加入memberid/storeid
			if ("member".equalsIgnoreCase(userType)) {
				relatedId = memberRepo.findMemberIdByUserId(bean.getUserId());
				subject.put("member_id", relatedId);
				responseJson.put("memberId", relatedId);
			}else if ("store".equalsIgnoreCase(userType)){
				relatedId = storeRepo.findStoreIdByUserId(bean.getUserId());
			    subject.put("store_id", relatedId);
			    responseJson.put("storeId", relatedId);
			}else {
				subject.put("admin", 000);
			}
			
			String token = jwtUtil.createToken(subject.toString());
			responseJson.put("token", token);
			responseJson.put("userId",bean.getUserId());
			responseJson.put("userType", bean.getUserType());
			responseJson.put("email",bean.getEmail());

			// JWT end
		}
		return responseJson.toString();
	}
		
//	各待補
	
//	@PostMapping("/memberLoginPost")
//	public String memberLogin(HttpSession session, @RequestBody String json) {
//		JSONObject responseJson = new JSONObject();
//		// 接收資料
//		JSONObject obj = new JSONObject(json);
//		String email = obj.isNull("email") ? null : obj.getString("email");
//		String password = obj.isNull("password") ? null : obj.getString("password");
//
//		// 驗證資料
//		if (email == null || email.length() == 0 || password == null || password.length() == 0) {
//			responseJson.put("success", false);
//			responseJson.put("message", "請輸入帳號與密碼");
//			return responseJson.toString();
//		}
//
//		// 呼叫model
//		User bean = userService.LoginUser(email, password);
//
//		// 回傳執行結果
//		if (bean == null) {
//			responseJson.put("success", false);
//			responseJson.put("message", "登入失敗");
//		} else {
//			session.setAttribute("user", bean);
//			responseJson.put("success", true);
//			responseJson.put("message", "登入成功");
//			
//	        // 2) 只信 DB 的 userType
//	        String userType = userService.findUsertypeByID(bean, password);
//	        if (!"member".equalsIgnoreCase(userType)) {
//	            String msg = "此入口僅限會員（member）登入";
//	            return null;
//	            
//	        }
//			
//			// JWT begin
//			JSONObject subject = new JSONObject()
//					.put("userId", bean.getUserId())
//					.put("userType", bean.getUserType());
//			String token = jwtUtil.createToken(subject.toString());
//			responseJson.put("token", token);
//			responseJson.put("userType", bean.getUserType());
//
//			// JWT end
//
//		}
//		return responseJson.toString();
//	}
	
	@GetMapping("/register") //註冊
	public String userReg() {
	
		return "/UserLogin"; //補功能	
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
	        responseJson.put("userId", bean.getUserId());       //亭雅加的
	        responseJson.put("userType", bean.getUserType());   //亭雅加的
	        responseJson .put("redirect", "/");  // 前端可依此跳頁
	        
	        //亭雅加的:註冊完就登入，也回 token
	        JSONObject subject = new JSONObject()
	        .put("email", bean.getEmail())
	        .put("userId", bean.getUserId())
	        .put("userType", bean.getUserType());
	        String token = jwtUtil.createToken(subject.toString());
	        responseJson.put("token", token);
	        
	        return  responseJson.toString();
	}
	
	
	@GetMapping("/memberProfile") //跳轉個人頁面
	public String userInfo(HttpSession session, Model model) {
		Object loginData = session.getAttribute("LOGIN_USER");
		if (loginData == null) {
			model.addAttribute("loginFirst", "請先登入");
		    model.addAttribute("redirect", "/api/userinfo");
		    return "/api/MemberProfile";
		    }
		    model.addAttribute("loginUser", loginData);		
		
		return "/MemberProfile"; 
		
	}
	
    // 登出
    @PostMapping("/logoutPost")
    public String logout(HttpSession session) {
        session.invalidate();
        return null;
    }
	
    

}
