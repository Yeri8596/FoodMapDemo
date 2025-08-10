package com.ispan.foodmap_final.utils;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.data.initialization")
public class DataInitializationConfig {
    
    private boolean enabled = false;
    private String mode = "never"; // never從不寫入, always每次寫入, if-empty資料庫空的時候才寫
    
    public boolean isEnabled() {
        return enabled;
    }
    
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    
    public String getMode() {
        return mode;
    }
    
    public void setMode(String mode) {
        this.mode = mode;
    }
}
