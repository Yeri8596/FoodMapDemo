package com.ispan.foodmap_final.service;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.Date;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ispan.foodmap_final.model.User;
import com.ispan.foodmap_final.model.Stores;
import com.ispan.foodmap_final.dto.member.MemberResponseDto;
import com.ispan.foodmap_final.dto.store.StoreRegisterDto;
import com.ispan.foodmap_final.model.Members;
import com.ispan.foodmap_final.repository.MemberRepository;
import com.ispan.foodmap_final.repository.StoresRepository;
import com.ispan.foodmap_final.repository.UserRepository;

import com.ispan.foodmap_final.dto.store.StoreRegisterDto;


@Service
@Transactional
public class UserService {

	@Autowired
	private UserRepository userRepo;

	@Autowired
	private PasswordEncoder pwdEncoder;
	
	@Autowired
	private MemberRepository memberRepo;
	
	@Autowired
	private StoresRepository storeRepo;
	
	

	public User findUserByID(User userId) {

		return userId;
	}

	public String findUsertypeByEmail(String email) {

		return userRepo.findUserTypeByEmail(email).getUserType();
	}
	
	public String findUsertypeByID(User userId, String userType) {

		return userType;
	}
	
	public Optional<User> findUserByEmail(String email) {

		return userRepo.findByEmail(email);
	}

	// 註冊
	
	public User registerUser(String email, String pwd, String userType) {
		if (userRepo.existsByEmail(email)) {
			return null; // 已存在
		} else {
			if (email != null && pwd != null && pwd.length() != 0) {

				User bean = new User();
				String hash = pwdEncoder.encode(pwd); // BCrypt 雜湊
				bean.setEmail(email);
				bean.setPassword(hash.getBytes(StandardCharsets.UTF_8)); // 保持欄位 byte[]，不動資料表
				bean.setUserType(userType);// 一般註冊僅供店家及使用者登入 管理員不開放註冊

				return userRepo.save(bean);
			}
			return null;
		}

	}
//  註冊會員
	
	public User registermember(String email, String pwd,String name,Date birthday,String phone, String userType) {
		if (userRepo.existsByEmail(email)) {
			return null; // 已存在
		} else {
			if (email != null && pwd != null && pwd.length() != 0 && name != null && birthday !=null && phone !=null) {
				//存user欄位
				
				User bean = new User();
				String hash = pwdEncoder.encode(pwd); // BCrypt 雜湊
				bean.setEmail(email);
				bean.setPassword(hash.getBytes(StandardCharsets.UTF_8)); // 保持欄位 byte[]，不動資料表
				bean.setUserType(userType);// 一般註冊僅供店家及使用者登入 管理員不開放註冊

				userRepo.save(bean);
//				存 member欄位
				
			    Members member = new Members();
			    member.setUsers(bean);          // 直接關聯 User
			    member.setPhone(phone);
			    member.setName(name);
			    member.setBirthday(birthday);
				
				memberRepo.save(member);
				return userRepo.save(bean);
			}
			return null;
		}
	}
// 		StoreRegisterDto storeRegisterDto,
	@Transactional(rollbackFor = Exception.class)
	public User registerStore(String email,String pwd,String userType) {
		if (userRepo.existsByEmail(email)) {
			return null; // 已存在
		} else {
			if (email != null && pwd != null && pwd.length() != 0   ) {
				//存user欄位
				
				User bean = new User();
				String hash = pwdEncoder.encode(pwd); // BCrypt 雜湊
				bean.setEmail(email);
				bean.setPassword(hash.getBytes(StandardCharsets.UTF_8)); // 保持欄位 byte[]，不動資料表
				bean.setUserType(userType);// 一般註冊僅供店家及使用者登入 管理員不開放註冊

				userRepo.save(bean);
//				存 store欄位
				
//				Stores stores = new Stores();
//				stores.setUser(bean);          // 直接關聯 User
////				stores.setName(storeRegisterDto.getName());
//				stores.setDescription(storeRegisterDto.getDescription());
//				stores.setAddress(storeRegisterDto.getAddress());
//				stores.setPhone(storeRegisterDto.getPhone());
//				
//				storeRepo.save(stores);
				return bean;
			}
			return null;
		}
	}
	
	// 登入
	public User LoginUser(String email, String inputPwd) {
		if (email != null && inputPwd != null && inputPwd.length() != 0) {
			Optional<User> optional = userRepo.findByEmail(email);
			if (optional != null && optional.isPresent()) {
				User bean = optional.get();
				byte[] stored = bean.getPassword();
				String storedHash = stored == null ? "" : new String(stored, StandardCharsets.UTF_8);
				if (pwdEncoder.matches(inputPwd, storedHash)) {
					return bean;
				}
			}
		}
		return null;
	}

	// 密碼更新
	public boolean updatePassword(String email, String oldPwd, String newPwd) {
		User bean = this.LoginUser(email, oldPwd);
		if (bean != null && newPwd != null && newPwd.length() != 0) {
			String newHash = pwdEncoder.encode(newPwd);
			bean.setPassword(newHash.getBytes(StandardCharsets.UTF_8));
			userRepo.save(bean);
			return true;
		}
		return false;
	}

	// ID刪除
	public User DeleteUserById(Integer userId) {
		Optional<User> user = userRepo.findById(userId);
		if (user != null) {
			userRepo.deleteById(userId);
		}
		return null;
	}

	// 依 Email 找使用者 (給 member 用)fin
//	public User findByEmail(String email) {
//		Optional<User> optional = userRepo.findByEmail(email);
//		return optional.orElse(null);
//	}
	
	public long getTotalUsersCount() {
        // 直接呼叫 JpaRepository 內建的 count() 方法
        return userRepo.count();
    }



//	 userID找memberId/storeId (測試中  先別用 By 博文
	 
//	 public Stores findStoreByUserId(Integer userId ,Stores storeId) {
//		 
//		 return storeId;
//	 }
//	
//	 public Members findMemberByUserId(Integer userId , Members memberId) {
//		 
//		 return memberId;
//	 }
//	 
}