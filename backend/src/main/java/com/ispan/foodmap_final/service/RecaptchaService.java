//package com.ispan.foodmap_final.service;
//
//import java.util.Map;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.http.*;
//import org.springframework.stereotype.Service;
//import org.springframework.util.*;
//import org.springframework.web.client.RestTemplate;
//
//@Service
//public class RecaptchaService {
//
//    @Value("${recaptcha.secret}") // application.properties 或環境變數帶入
//    private String secret;
//
//    private static final String VERIFY_URL = "https://www.google.com/recaptcha/api/siteverify";
//
//    public boolean verify(String token, String remoteIp) {
//        if (token == null || token.isBlank()) return false;
//
//        try {
//            RestTemplate rt = new RestTemplate();
//
//            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
//            form.add("secret", secret);
//            form.add("response", token);
//            if (remoteIp != null && !remoteIp.isBlank()) {
//                form.add("remoteip", remoteIp);
//            }
//
//            HttpHeaders headers = new HttpHeaders();
//            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
//
//            ResponseEntity<Map> resp =
//                rt.postForEntity(VERIFY_URL, new HttpEntity<>(form, headers), java.util.Map.class);
//
//            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
//                Object ok = resp.getBody().get("success");
//                return (ok instanceof Boolean) && (Boolean) ok;
//            }
//        } catch (Exception e) {
//            // 可換 logger.warn
//            e.printStackTrace();
//        }
//        return false;
//    }
//}
//
