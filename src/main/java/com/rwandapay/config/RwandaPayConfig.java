package com.rwandapay.config;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RwandaPayConfig {
    private String apiKey;
    private boolean sandbox;
    private int timeout;
    private int maxRetries;
    
    public static class RwandaPayConfigBuilder {
        private boolean sandbox = true;
        private int timeout = 30000;
        private int maxRetries = 3;
    }
    
    public String getBaseUrl() {
        return sandbox 
            ? "https://sandbox-api.rwandapay.rw/api/v1"
            : "https://api.rwandapay.rw/api/v1";
    }
}