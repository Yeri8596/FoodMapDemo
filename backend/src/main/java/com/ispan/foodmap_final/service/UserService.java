package com.ispan.foodmap_final.service;

import java.util.Optional;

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

	public User findUserByID(User userId) {
		
		return userId;
	}
	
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

	public Optional<User> LoginUser(String email, String inputPwd) {
		User user = userRepo.findByEmail(email);

		//Email + 密碼驗證
        if (user != null && pwdEncoder.matches(inputPwd, user.getPassword())) {
            return Optional.of(user);
        }
        System.out.println("登入不成功");
        return Optional.empty();
        //
	}
	
	
	public User updatePassword(User userId , String oldPwd , String newPwd) {
		  User user = userRepo.findById(userId);
		  //登入才能用 先透過ID找到用戶 比對舊密碼
	        if (!pwdEncoder.matches(oldPwd, user.getPassword())) {
	            throw new IllegalArgumentException("舊密碼不正確");
	        }
	        user.setPassword(pwdEncoder.encode(newPwd));
	        return userRepo.save(user);
	}

	public User DeleteUserByEmail(String email) {
        User user = userRepo.findByEmail(email);
        if (user != null) {
        	userRepo.delete(user);
        } 
        return null;
	}	
}