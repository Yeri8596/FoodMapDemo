package com.ispan.foodmap_final.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import com.ispan.foodmap_final.model.LoginAudit;
import com.ispan.foodmap_final.service.LoginAuditService;

@RestController
@RequestMapping("/api")
public class LoginAuditController {

    @Autowired
    private LoginAuditService auditService;

    /**
     * 讀取登入稽核紀錄（分頁）
     * GET /api/audits?page=0&size=20&email=xxx&statusCode=200
     */
    @GetMapping("/audits")
    public Page<LoginAudit> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) Integer statusCode) {
        return auditService.list(email, statusCode, page, size);
    }
}
