package com.ispan.foodmap_final.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.ispan.foodmap_final.utils.JwtInterCeptor;

@Configuration
@EnableTransactionManagement
public class SpringConfig implements WebMvcConfigurer {

	@Autowired
	private JwtInterCeptor jwtInterCeptor;

	@Override
	public void addCorsMappings(CorsRegistry registry) {
		registry.addMapping("/api/**") // 你的後端 API 前綴
				// 將 allowedOrigins 改為 allowedOriginPatterns
				.allowedOrigins("http://localhost:5173","http://www.eeit.com.tw:5173") // 前端開發位址
				.allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS").allowedHeaders("*")
//				.allowedHeaders("/login/**")
				.allowCredentials(true)
				;

		registry.addMapping("/") // 改免登入可看範圍
				.allowedMethods("GET", "POST", "PUT", "DELETE");
	}

	@Override
	public void addInterceptors(InterceptorRegistry registry) {

		registry.addInterceptor(jwtInterCeptor)
				.addPathPatterns("/api/**") //過濾路徑
				.excludePathPatterns(
						// 登入/註冊
						"/api/login/**",
						"/api/loginPost",
						"/api/register",
						"/api/registerPost",
						"/api/memberLoginPost",
						"/api/storeLoginPost",
						"/api/memberRegisterPost",
						"/api/storeRegisterPost",
						"/api/payment/return", 
						
						// 新增讓未登入也能看評論
//					    "/api/reviews/store/**",
//					    "/api/reviews/store/*/average-rating",
//					    "/api/reviews/store/*/summary",
						
						// 店家 / 商品 查詢 → 放行
						"/api/stores",				// 店家清單
						"/api/stores/*",          	// 店家詳情
						"/api/stores/*/photo",      // 放行店家圖片
					    "/api/products/*/photo",    // 放行商品圖片
					    "/api/products/findByStore",
			            
					    // 靜態資源
						"/",
						"/**/*.css", 
						"/**/*.js",
						"/**/*.png",
						"/**/*.jpg",
						"/**/*.jpeg", 
						"/**/*.gif",
						"/error/**",
						"/api/recaptchaOnly",
						
						//後台數據
						"/api/audits",
						"/api/audits/**",
						"/api/__audit_test",
						"/api/__audit_test/**"
						); // 排除過濾路徑

//		registry.addInterceptor(jwtInterCeptor)
//				.addPathPatterns("/api/**") // 過濾路徑
//				.excludePathPatterns("api/login/**", "api/register", "/"); // 排除過濾路徑

	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

}
