package com.rwandapay.service;

import com.rwandapay.http.HttpClient;
import com.rwandapay.model.ApiResponse;
import com.rwandapay.model.CheckoutSession;
import com.rwandapay.exception.RwandaPayException;
import lombok.RequiredArgsConstructor;
import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class CheckoutService {
    private final HttpClient httpClient;
    
    public ApiResponse<CheckoutSession> initialize(
        double amount,
        String txRef,
        CheckoutSession.CheckoutCustomer customer,
        String currency,
        String redirectUrl,
        String webhookUrl,
        String description,
        Map<String, Object> meta
    ) throws RwandaPayException {
        
        if (amount < 100) {
            throw new RwandaPayException.ValidationException("Minimum amount is 100 RWF");
        }
        if (amount > 1000000) {
            throw new RwandaPayException.ValidationException("Maximum amount is 1,000,000 RWF");
        }
        if (txRef == null || txRef.isEmpty()) {
            throw new RwandaPayException.ValidationException("Transaction reference is required");
        }
        if (customer == null || customer.getName() == null || customer.getEmail() == null || customer.getPhone() == null) {
            throw new RwandaPayException.ValidationException("Customer name, email, and phone are required");
        }
        
        Map<String, Object> request = new HashMap<>();
        request.put("amount", amount);
        request.put("tx_ref", txRef);
        request.put("customer", customer);
        request.put("currency", currency != null ? currency : "RWF");
        
        if (redirectUrl != null) request.put("redirect_url", redirectUrl);
        if (webhookUrl != null) request.put("webhook_url", webhookUrl);
        if (description != null) request.put("description", description);
        if (meta != null) request.put("meta", meta);
        
        return httpClient.post("/checkout/initialize", request, 
            new com.google.gson.reflect.TypeToken<ApiResponse<CheckoutSession>>(){}.getType());
    }
    
    public ApiResponse<CheckoutSession> verify(String sessionId) throws RwandaPayException {
        if (sessionId == null || sessionId.isEmpty()) {
            throw new RwandaPayException.ValidationException("Session ID is required");
        }
        return httpClient.get("/checkout/" + sessionId + "/verify", 
            new com.google.gson.reflect.TypeToken<ApiResponse<CheckoutSession>>(){}.getType());
    }
    
    public String getPaymentUrl(String sessionId) {
        try {
            ApiResponse<CheckoutSession> response = verify(sessionId);
            return response.getData().getPaymentUrl();
        } catch (RwandaPayException e) {
            return null;
        }
    }
}