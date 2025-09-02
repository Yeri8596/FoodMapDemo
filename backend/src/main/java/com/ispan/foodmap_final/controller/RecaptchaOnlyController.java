package com.ispan.foodmap_final.controller;

import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api")
public class RecaptchaOnlyController {

	@Value("${reca.secret}")
	private String secret;
	
    @PostMapping("/recaptchaOnly")
    public String recaptchaOnly(@RequestBody Map<String, String> body) {
        String token = body.get("recaptchaToken");

        JSONObject responseJson = new JSONObject();
        
        if (token == null || token.isBlank()) {
            responseJson.put("success", false);
            responseJson.put("message", "缺少 reCAPTCHA token");
            return responseJson.toString();
        }

        boolean captchaOk = verifyRecaptcha(token);
        if (!captchaOk) {
            responseJson.put("success", false);
            responseJson.put("message", "reCAPTCHA 驗證失敗");
            return responseJson.toString();
        }

        responseJson.put("success", true);
        responseJson.put("message", "reCAPTCHA 驗證成功！");
        return responseJson.toString();
    }

    private boolean verifyRecaptcha(String token) {
    	
        String url = "https://www.google.com/recaptcha/api/siteverify";

        try {
            RestTemplate restTemplate = new RestTemplate();
            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("secret", secret);
            params.add("response", token);

            String result = restTemplate.postForObject(url, params, String.class);
            JSONObject json = new JSONObject(result);
            return json.getBoolean("success");
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}

