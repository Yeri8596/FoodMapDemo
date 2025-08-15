package com.ispan.foodmap_final.service;

import java.util.Arrays;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


import com.ispan.foodmap_final.model.User;
import com.ispan.foodmap_final.repository.UserRepository;

import jakarta.transaction.Transactional;


@Service
@Transactional
public class UserService {

	@Autowired
	private UserRepository userRepo;

//	@Autowired
//	private PasswordEncoder pwdEncoder;

	public User findUserByID(User userId) {
		
		return userId;
	}
	
	public User findUserByEmail(User userId, String email) {

		return userId;
	}

	//註冊待補
//	public User registerUser(String email, String password) {
//		byte[] encodedPwd = pwdEncoder.encode(password);
//		User user = new User();
//		user.setEmail(email);
//		user.setPassword(encodedPwd);
//
//		return userRepo.save(user);
//	}

	public User LoginUser(String email, String inputPwd ) {
		if(email!=null  && inputPwd!=null && inputPwd.length()!=0) {
			Optional<User> optional = userRepo.findByEmail(email);
			if(optional!=null && optional.isPresent()) {
				if(inputPwd!=null && inputPwd.length()!=0) {
					User user = optional.get();
					byte[] pass = user.getPassword();
					byte[] temp = inputPwd.getBytes();
					if(Arrays.equals(pass, temp)) {
						return user;
					}
				}
			}
		}
		return null;
	}
	
	public boolean updatePassword(String email , String oldPwd , String newPwd) {
		User bean = this.LoginUser(email, oldPwd);
		if(bean!=null && newPwd!=null && newPwd.length()!=0) {
			byte[] temp = newPwd.getBytes();
			bean.setPassword(temp);
			userRepo.save(bean);
			return true;
		}
		return false;
	}

	//先做ID刪除
	public User DeleteUserById(Integer userId) { 
        Optional<User> user = userRepo.findById(userId);
        if (user != null) {
        	userRepo.deleteById(userId);
        } 
        return null;
	}	
} 