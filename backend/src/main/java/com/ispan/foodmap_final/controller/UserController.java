package com.ispan.foodmap_final.controller;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.Optional;

import org.hibernate.usertype.UserType;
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

import com.ispan.foodmap_final.dto.store.StoreRegisterDto;
import com.ispan.foodmap_final.model.Stores;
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

    private final EcpayContoller ecpayContoller;

	@Autowired
	private UserService userService;
	
	@Autowired
	private StoresService storeService;
	
	@Autowired
	private MembersService membersService;
	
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

//			條件判斷 依身分組加入memberid/storeid
			if ("member".equalsIgnoreCase(userType)) {
				subject.put("member_id", memberRepo.findMemberIdByUserId(bean.getUserId()) );
			}else if ("store".equalsIgnoreCase(userType)){
				subject.put("store_id", storeRepo.findStoreIdByUserId(bean.getUserId()) );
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
	
//	member登入
	
	@PostMapping("/memberLoginPost")
	public String memberLogin(HttpSession session, @RequestBody String json) {
		JSONObject responseJson = new JSONObject();
		// 接收資料
		JSONObject obj = new JSONObject(json);
		String email = obj.isNull("email") ? null : obj.getString("email");
		String password = obj.isNull("password") ? null : obj.getString("password");
//		前端寫入
//		String usertype = obj.getString("usertype");
		
		// 驗證資料
		if (email == null || email.length() == 0 || password == null || password.length() == 0) {
			responseJson.put("success", false);
			responseJson.put("message", "請輸入帳號與密碼");
			return responseJson.toString();
		}	

		// 呼叫model
		User bean = userService.LoginUser(email, password);

		// 2) 只信 DB 的 userType
		String userType = userService.findUsertypeByEmail(email);
		
		
		// 回傳執行結果
		if (bean == null) {
			responseJson.put("success", false);
			responseJson.put("message", "登入失敗");
		}else if(!"member".equalsIgnoreCase(userType) ) {
			responseJson.put("success", false);
			responseJson.put("message", "非一般會員帳號");			
        }else{
			session.setAttribute("user", bean);
			responseJson.put("success", true);
			responseJson.put("message", "登入成功");
			

			
			// JWT begin
			JSONObject subject = new JSONObject()
					.put("email",bean.getEmail())
					.put("userId", bean.getUserId())
					.put("memberId",membersService.findByUserId(bean.getUserId()) )
					.put("userType", bean.getUserType());

			subject.put("member_id", memberRepo.findMemberIdByUserId(bean.getUserId()) );

			String token = jwtUtil.createToken(subject.toString());
			responseJson.put("token", token);
			responseJson.put("userId",bean.getUserId());
			responseJson.put("userType", bean.getUserType());
			responseJson.put("memberId",membersService.findByUserId(bean.getUserId()));
			responseJson.put("email",bean.getEmail());
			
			// JWT end

		}
		return responseJson.toString();
		
	}

//	store登入
	
	@PostMapping("/storeLoginPost")
	public String storeLogin(HttpSession session, @RequestBody String json) {
		JSONObject responseJson = new JSONObject();
		// 接收資料
		JSONObject obj = new JSONObject(json);
		String email = obj.isNull("email") ? null : obj.getString("email");
		String password = obj.isNull("password") ? null : obj.getString("password");
		
		//		前端寫入
//		String usertype = obj.getString("usertype");
		
		// 驗證資料
		if (email == null || email.length() == 0 || password == null || password.length() == 0) {
			responseJson.put("success", false);
			responseJson.put("message", "請輸入帳號與密碼");
			return responseJson.toString();
		}	

		// 呼叫model
		User bean = userService.LoginUser(email, password);

		// 2) 只信 DB 的 userType
		String userType = userService.findUsertypeByEmail(email);
		
		
		// 回傳執行結果
		if (bean == null) {
			responseJson.put("success", false);
			responseJson.put("message", "登入失敗");
		}else if(!"store".equalsIgnoreCase(userType) ) {
			responseJson.put("success", false);
			responseJson.put("message", "非一般會員帳號");			
        }else{
			session.setAttribute("user", bean);
			responseJson.put("success", true);
			responseJson.put("message", "登入成功");
			

			
			// JWT begin
			JSONObject subject = new JSONObject()
					.put("email",bean.getEmail())
					.put("userId", bean.getUserId())
					.put("storeId",storeService.findStoresById(bean.getUserId()) )
					.put("userType", bean.getUserType());
					

			subject.put("store_id", storeRepo.findStoreIdByUserId(bean.getUserId()) );

			String token = jwtUtil.createToken(subject.toString());
			responseJson.put("token", token);
			responseJson.put("userId",bean.getUserId());
			responseJson.put("userType", bean.getUserType());
			responseJson.put("storeId",storeService.findStoresById(bean.getUserId()));
			responseJson.put("email",bean.getEmail());
			
			// JWT end

		}
		return responseJson.toString();
		
	}
	
	//註冊
	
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
	        responseJson .put("redirect", "/");  // 前端可依此跳頁
	        return  responseJson.toString();
	}
	
	
//	一般會員註冊
	@PostMapping("/memberRegisterPost")
	 public String memberRegister(@RequestBody String body, HttpSession session) {
       JSONObject obj = new JSONObject(body);
       String email    = obj.isNull("email")    ? null : obj.getString("email");
       String password = obj.isNull("password") ? null : obj.getString("password");
       String name = obj.isNull("name") ? null : obj.getString("name");
       
       String b = obj.optString("birthday", null);
       Date birthday = null;
       if (b != null && !b.isBlank()) {
           birthday = Date.from(LocalDate.parse(b)
               .atStartOfDay(ZoneId.of("Asia/Taipei")).toInstant());
       }
       
       String phone = obj.isNull("phone") ? null : obj.getString("phone");
       String type = obj.isNull("userType") ? null : obj.getString("userType");
       
       JSONObject responseJson = new JSONObject();

       if (email == null || email.isBlank() || password == null || password.isBlank()) {
           responseJson.put("success", false);
           responseJson.put("message", "輸入資料不完整");
           return responseJson.toString();
       }

	        // 嘗試建立使用者（已存在則回 null）
	       User bean = userService.registermember(email, password,name,birthday,phone,type);
	       
	       if (bean == null) {
	            responseJson.put("success", false);
	            responseJson.put("message", "帳號已存在或資料不完整");
	            
	            return responseJson.toString();
	        }
	          
	        responseJson .put("success", true);
	        responseJson .put("message", "註冊成功，請登入");
	        responseJson .put("redirect", "/");  // 前端可依此跳頁
	        return  responseJson.toString();
	}
	
//	===========================================
//	商家註冊 測試中 by 博文
	@PostMapping("/storeRegisterPost")
	 public String storeRegister(@RequestBody String body, HttpSession session,StoreRegisterDto storeRegisterDto) {
       JSONObject obj = new JSONObject(body);
       String email    = obj.isNull("email")    ? null : obj.getString("email");
       String password = obj.isNull("password") ? null : obj.getString("password");
       String name = obj.isNull("name") ? null : obj.getString("name");
       String description = obj.isNull("description") ? null : obj.getString("description");
       String address =obj.isNull("address") ? null : obj.getString("address");
       String phone = obj.isNull("phone") ? null : obj.getString("phone");
       String type = obj.isNull("userType") ? null : obj.getString("userType");
       
       JSONObject responseJson = new JSONObject();

       if (email == null || email.isBlank() || password == null || password.isBlank()) {
           responseJson.put("success", false);
           responseJson.put("message", "輸入資料不完整");
           return responseJson.toString();
       }
	        // 嘗試建立使用者（已存在則回 null）
//      										 storeRegisterDto,
	       User bean = userService.registerStore(email, password ,type);
	       
	       if (bean == null) {
	            responseJson.put("success", false);
	            responseJson.put("message", "帳號已存在或資料不完整");
	            
	            return responseJson.toString();
	        }
	       
	    // === 建立 Stores 並關聯剛建立的 User ===
	       Stores stores = new Stores();
	       stores.setUser(bean);                        // 直接關聯 User

	       // ★改這裡：使用前面從 body 解析出的變數
	       stores.setName(name);
	       stores.setDescription(description);
	       stores.setAddress(address);
	       stores.setPhone(phone);

	       storeRepo.save(stores);
	       
	        responseJson .put("success", true);
	        responseJson .put("message", "已註冊成功，請待管理員審核上架");
	        responseJson .put("redirect", "/");  // 前端可依此跳頁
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
