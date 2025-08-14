package com.ispan.foodmap_final.jwt;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtInterCeptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request,
            HttpServletResponse response, Object handler) throws Exception {

        String method = request.getMethod();
        if (!"OPTIONS".equals(method)) {
            // 是否有"已登入"的資訊
            String auth = request.getHeader("Authorization");
            JSONObject user = this.processAuthorizationHeader(auth);
            if (user == null || user.length() == 0) {
                // 沒有"已登入"資訊：阻止使用者呼叫？
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setHeader("Access-Control-Allow-Credentials", "true");
                response.setHeader("Access-Control-Allow-Origin", "*");
                response.setHeader("Access-Control-Allow-Headers", "*");

                return false;
            } else {
                // 權限檢查不通過回傳false
            }
        }
        return true;
    }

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
