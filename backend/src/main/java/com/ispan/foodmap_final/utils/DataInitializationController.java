package com.ispan.foodmap_final.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin/data")
public class DataInitializationController {
    
    @Autowired
    private DataInitializationService dataInitializationService;
    
    @Autowired
    private DataInitializationConfig config;
    
    @GetMapping("/init")
    public Map<String, Object> initializeData() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 暫時啟用初始化功能
            boolean originalEnabled = config.isEnabled();
            String originalMode = config.getMode();
            
            config.setEnabled(true);
            config.setMode("always");
            
            // 執行初始化
            dataInitializationService.run(null);
            
            // 恢復原設定
            config.setEnabled(originalEnabled);
            config.setMode(originalMode);
            
            response.put("success", true);
            response.put("message", "資料初始化完成");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "資料初始化失敗: " + e.getMessage());
        }
        
        return response;
    }
    
    @GetMapping("/status")
    public Map<String, Object> getInitializationStatus() {
        Map<String, Object> response = new HashMap<>();
        response.put("enabled", config.isEnabled());
        response.put("mode", config.getMode());
        return response;
    }
}
