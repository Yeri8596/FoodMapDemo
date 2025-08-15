package com.ispan.foodmap_final.controller;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ispan.foodmap_final.jwt.JwtUtil;
import com.ispan.foodmap_final.model.User;
import com.ispan.foodmap_final.service.UserService;

import jakarta.servlet.http.HttpSession;


@RestController
@RequestMapping("/ajax/secure")
public class LoginController {
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private JwtUtil jwtUtil;
	
//	@PostMapping("/loginpost")
//	public String login(HttpSession session, @RequestBody String json) {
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
//			// JWT begin
//			JSONObject subject = new JSONObject()
//					.put("custid", bean.getUserId())
//					.put("email", bean.getEmail());
//			String token = jwtUtil.createToken(subject.toString());
//			responseJson.put("token", token);
//			responseJson.put("user", bean.getEmail());
//
//			// JWT end
//
//		}
//		return responseJson.toString();
//	}
//
//

}

