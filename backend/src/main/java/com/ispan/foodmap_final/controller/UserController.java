package com.ispan.foodmap_final.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import com.ispan.foodmap_final.service.UserService;


@Controller
public class UserController {

	@Autowired
	private UserService userService;
	
	@GetMapping("/user/login")
	public String userLogin() {
		
		
		
		return null ; //補功能
		
	}
		
	@GetMapping("/user/register")
	private String userReg() {
	
		return "user/login"; //補功能
		
	}
	
	@GetMapping("/user/userinfo")
	private String userInfo() {
	
		return "user/info"; //補功能
		
	}
	
	@PostMapping("/user/loginPost")
	public String loginPost() {
	
	//功能待補
	return "user/info" ;
	}
	
}
