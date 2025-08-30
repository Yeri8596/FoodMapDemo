package com.ispan.foodmap_final.utils;

import java.io.IOException;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtInterCeptor implements HandlerInterceptor {

//    @Override
//    public boolean preHandle(HttpServletRequest request,
//            HttpServletResponse response, Object handler) throws Exception {
//
//        String method = request.getMethod();
//        if (!"OPTIONS".equals(method)) {
//            // 是否有"已登入"的資訊
//            String auth = request.getHeader("Authorization");
//            JSONObject user = this.processAuthorizationHeader(auth);
//            if (user == null || user.length() == 0) {
//                // 沒有"已登入"資訊：阻止使用者呼叫？
//                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
//                response.setHeader("Access-Control-Allow-Credentials", "true");
//                response.setHeader("Access-Control-Allow-Origin", "*");
//                response.setHeader("Access-Control-Allow-Headers", "*");
//
//                return false;
//            } else {
//                // 權限檢查不通過回傳false
//            }
//        }
//        return true;
//    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object h) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) return true;

        String auth = req.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.setContentType("application/json;charset=UTF-8");
            res.getWriter().write("{\"message\":\"Missing or bad Authorization header\"}");
            System.out.println("[JWT] 401: missing/bad header, uri=" + req.getRequestURI());
            return false;
        }
        String token = auth.substring(7);
        String data = jwtUtil.validateToken(token); // 你的工具方法
        if (data == null || data.isBlank()) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.setContentType("application/json;charset=UTF-8");
            res.getWriter().write("{\"message\":\"Invalid or expired token\"}");
            System.out.println("[JWT] 401: invalid/expired token, uri=" + req.getRequestURI());
            return false;
        }
        req.setAttribute("authUser", new JSONObject(data));
        
        return true;
    }
    
//	// 測試過濾權限
//    private void redirectToLogin(HttpServletResponse res, String uri) throws IOException {
//        if (uri.startsWith("/member")) {
//            res.sendRedirect("/login/MemberLogin");
//        } else if (uri.startsWith("/cart")) {
//            res.sendRedirect("/login/MemberLogin");
//        } else if (uri.startsWith("/store")) {
//            res.sendRedirect("/login/StoreLogin");
//        } else {
//            res.sendRedirect("/");
//        }
//    }
    
    
    
    @Autowired
    private JwtUtil jwtUtil;

    private JSONObject processAuthorizationHeader(String auth) {
        if (auth != null && auth.length() != 0 && auth.startsWith("Bearer ")) {
            String token = auth.substring(7); // 移除前綴的'Bearer '
            String data = jwtUtil.validateToken(token);
            if (data != null && data.length() != 0) {
                return new JSONObject(data);
            }
        }
        return null;
    }
    
    
    

}
