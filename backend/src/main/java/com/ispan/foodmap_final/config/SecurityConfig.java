//package com.ispan.foodmap_final.config;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//
//@Configuration
//@EnableWebSecurity
//public class SecurityConfig {
//
//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//        http
//            .csrf(csrf -> csrf.disable()) // 前後端分離通常關掉
//            .cors(cors -> {})             // 如果有 CORS 配置，可以在這裡接
//            .authorizeHttpRequests(auth -> auth
//                .requestMatchers("/api/auth/**").permitAll()          // 登入/註冊 API 不需登入
//                .requestMatchers("/api/admin/**").hasRole("ADMIN")    // 管理員才能進
//                .requestMatchers("/api/member/**").hasAnyRole("MEMBER", "ADMIN") // 會員/管理員
//                .anyRequest().authenticated()                        // 其他要登入
//            );
//
//        return http.build();
//    }
//}
//
