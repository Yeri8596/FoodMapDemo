package com.ispan.foodmap_final.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import com.ispan.foodmap_final.model.LoginAudit;
import com.ispan.foodmap_final.repository.LoginAuditRepository;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import jakarta.servlet.http.HttpServletRequest;

@Service
public class LoginAuditService {

    @Autowired
    private LoginAuditRepository repo;

 // 類別內新增 logger（可選）
    private static final Logger log = LoggerFactory.getLogger(LoginAuditService.class);

    @Transactional(propagation = Propagation.REQUIRES_NEW) // ★獨立交易，避免被外層回滾
    public void record(String email, HttpServletRequest req, int status) {
        LoginAudit a = new LoginAudit();
        a.setAttemptTime(LocalDateTime.now());
        a.setEmail((email == null || email.isBlank()) ? null : email);
        a.setIp(extractClientIp(req));
        a.setStatusCode(status);
        a.setPath(req != null ? req.getRequestURI() : "/memberLoginPost");
        a.setUserAgent(req != null ? req.getHeader("User-Agent") : null);

        
        // ★立即寫入資料庫
        repo.saveAndFlush(a);

        if (log.isDebugEnabled()) {
            log.debug("LoginAudit saved: email={}, ip={}, status={}", a.getEmail(), a.getIp(), a.getStatusCode());
        }
    }
    
    /** 分頁查詢（可選擇 email 關鍵字與狀態碼） */
    public Page<LoginAudit> list(String email, Integer statusCode, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        boolean hasEmail = email != null && !email.isBlank();
        boolean hasStatus = statusCode != null;

        if (hasEmail && hasStatus) {
            return repo.findByEmailContainingIgnoreCaseAndStatusCodeOrderByAttemptTimeDesc(email, statusCode, pageable);
        } else if (hasEmail) {
            return repo.findByEmailContainingIgnoreCaseOrderByAttemptTimeDesc(email, pageable);
        } else if (hasStatus) {
            return repo.findByStatusCodeOrderByAttemptTimeDesc(statusCode, pageable);
        }
        return repo.findAllByOrderByAttemptTimeDesc(pageable);
    }

    private String extractClientIp(HttpServletRequest request) {
        if (request == null) return null;
        String[] headers = { "X-Forwarded-For", "X-Real-IP", "CF-Connecting-IP" };
        for (String h : headers) {
            String v = request.getHeader(h);
            if (v != null && !v.isBlank()) {
                // X-Forwarded-For: client, proxy1, proxy2...
                return v.split(",")[0].trim();
            }
        }
        return request.getRemoteAddr();
    }

    
    
    private String emptyToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }
}
