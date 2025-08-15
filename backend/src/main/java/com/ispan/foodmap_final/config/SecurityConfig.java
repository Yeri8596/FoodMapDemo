package com.ispan.foodmap_final.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//
//@Configuration
//@EnableWebSecurity
//public class SecurityConfig {

//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//        http
//            .authorizeHttpRequests(authorize -> authorize
//                .anyRequest().permitAll() // 所有請求都允許，不需要登入
//            )
//            .csrf().disable()           // 如果你是測試前端或 Postman 用，關掉 CSRF
//            .formLogin().disable();     // 關掉登入頁面
//        return http.build();
//    }//正式完成前要刪掉
    

//        @Autowired
//        private JwtAuthFilter jwtAuthFilter;
//
//        @Bean
//        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//        	  http.csrf(csrf -> csrf.disable())
//              .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//              .authorizeHttpRequests(auth -> auth
//                  .requestMatchers("/api/login").permitAll()
//                  .anyRequest().authenticated())
//              .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
//          return http.build();
//        }    
//}
