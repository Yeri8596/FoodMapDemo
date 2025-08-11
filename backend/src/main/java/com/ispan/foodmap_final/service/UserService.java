package com.ispan.foodmap_final.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.ispan.foodmap_final.model.User;
import com.ispan.foodmap_final.repository.UserRepository;

@Service
public class UserService {

	@Autowired
	private UserRepository userRepo;

	@Autowired
	private PasswordEncoder pwdEncoder;

	public User findUserByEmail(User userId, String email) {

		return userId;
	}

	public User registerUser(String email, String password) {
		String encodedPwd = pwdEncoder.encode(password);
		User user = new User();
		user.setEmail(email);
		user.setPassword(encodedPwd);

		return userRepo.save(user);
	}

	public User LoginUser(String email, String inputPwd) {
		User user = userRepo.findByEmail(email);

		if (user == null) {
			return null;
		} else {
			boolean result = pwdEncoder.matches(inputPwd, user.getPassword());

			if (result) {
				return user;
			} // 待補分類功能 usertype 跳轉不同頁面
		}
		return null;
	}

	public User updatePassword(String password) {

		// 先驗證密碼 再重新提供更改欄 需兩次相同才可送出

		return null;
	}

	public User DeleteUserByEmail(String email) {
        User user = userRepo.findByEmail(email);
        if (user != null) {
        	userRepo.delete(user);
        } 
        return null;
	}	
}