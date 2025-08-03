//package com.ispan.foodmap_final.DDD.users;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//
//@Service
//public class UserService {
//
//	@Autowired
//	private UserRepository userRepo;
//
//	@Autowired
//	private PasswordEncoder pwdEncoder;
//
//	public User findUserByEmail(User userId, String email) {
//
//		return userId;
//	}
//
//	public User registerMemeber(String email, String password) {
//		String encodedPwd = pwdEncoder.encode(password);
//		User user = new User();
//		user.setEmail(email);
//		user.setPassword(encodedPwd);
//
//		return userRepo.save(user);
//	}
//
//	public User checkLogin(String email, String inputPwd) {
//		User user = userRepo.findByEmail(email);
//
//		if (user == null) {
//			return null;
//		} else {
//			boolean result = pwdEncoder.matches(inputPwd, user.getPassword());
//
//			if (result) {
//				return user;
//			}
//		}
//		return null;
//	}
//
//}
package com.ispan.foodmap_final.service;


