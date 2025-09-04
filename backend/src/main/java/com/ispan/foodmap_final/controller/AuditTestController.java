// backend/src/main/java/com/ispan/foodmap_final/controller/AuditTestController.java
package com.ispan.foodmap_final.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

@RestController
public class AuditTestController {

    @Autowired
    private com.ispan.foodmap_final.service.LoginAuditService loginAuditService;

    // 同時支援根路徑與 /api 底下
    @PostMapping("/__audit_test")
    public String auditTest(HttpServletRequest request,
                            @RequestParam(required = false) String email,
                            @RequestParam(required = false) Integer status) {
        if (email == null || email.isBlank()) email = "debug@test.com";
        if (status == null) status = 200;
        loginAuditService.record(email, request, status);
        return "ok";
    }
}
