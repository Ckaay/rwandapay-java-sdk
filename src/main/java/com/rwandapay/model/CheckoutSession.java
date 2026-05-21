package com.rwandapay.model;

import com.google.gson.annotations.SerializedName;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CheckoutSession {
    @SerializedName("session_id")
    private String sessionId;
    
    private String reference;
    private double amount;
    private String currency;
    private String status;
    
    @SerializedName("payment_url")
    private String paymentUrl;
    
    @SerializedName("expires_at")
    private String expiresAt;
    
    private CheckoutCustomer customer;
    
    @Data
    @Builder
    public static class CheckoutCustomer {
        private String name;
        private String email;
        private String phone;
    }
}