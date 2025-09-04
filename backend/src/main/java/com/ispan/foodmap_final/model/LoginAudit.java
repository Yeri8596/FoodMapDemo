package com.ispan.foodmap_final.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "login_audit")
public class LoginAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 嘗試時間（後端以系統時間記錄） */
    @Column(name = "attempt_time", nullable = false)
    private LocalDateTime attemptTime;

    /** 登入使用的 email（允許空，若解析不到就存 null） */
    @Column(name = "email", length = 255)
    private String email;

    /** 來源 IP（含 Proxy 時優先取 X-Forwarded-For 第一段） */
    @Column(name = "ip", length = 45)
    private String ip;

    /** 回應狀態碼（200 / 404 / 500…） */
    @Column(name = "status_code", nullable = false)
    private Integer statusCode;

    /** 請求路徑（應為 /loginpost） */
    @Column(name = "path", length = 128, nullable = false)
    private String path;

    /** 使用者代理（瀏覽器 UA），方便追蹤 */
    @Column(name = "user_agent", length = 512)
    private String userAgent;

    // ===== getter / setter =====
    public Long getId() { return id; }
    public LocalDateTime getAttemptTime() { return attemptTime; }
    public void setAttemptTime(LocalDateTime attemptTime) { this.attemptTime = attemptTime; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }
    public Integer getStatusCode() { return statusCode; }
    public void setStatusCode(Integer statusCode) { this.statusCode = statusCode; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
}
