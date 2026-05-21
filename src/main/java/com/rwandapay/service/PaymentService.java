package com.rwandapay.service;

import com.rwandapay.http.HttpClient;
import com.rwandapay.model.ApiResponse;
import com.rwandapay.model.PaymentRequest;
import com.rwandapay.model.PaymentResponse;
import com.rwandapay.exception.RwandaPayException;
import lombok.RequiredArgsConstructor;
import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class PaymentService {
    private final HttpClient httpClient;
    
    public ApiResponse<PaymentResponse> collect(PaymentRequest request) throws RwandaPayException {
        if (request.getAmount() < 100) {
            throw new RwandaPayException.ValidationException("Minimum amount is 100 RWF");
        }
        if (request.getAmount() > 1000000) {
            throw new RwandaPayException.ValidationException("Maximum amount is 1,000,000 RWF");
        }
        if (request.getPhone() == null || request.getPhone().isEmpty()) {
            throw new RwandaPayException.ValidationException("Phone number is required");
        }
        if (request.getNetwork() == null || request.getNetwork().isEmpty()) {
            throw new RwandaPayException.ValidationException("Network is required");
        }
        if (!request.getNetwork().equals("MTN") && !request.getNetwork().equals("Airtel")) {
            throw new RwandaPayException.ValidationException("Network must be MTN or Airtel");
        }
        
        Map<String, Object> payload = new HashMap<>();
        payload.put("amount", request.getAmount());
        payload.put("phone", request.getPhone());
        payload.put("network", request.getNetwork());
        
        if (request.getReference() != null) payload.put("reference", request.getReference());
        if (request.getMetadata() != null) payload.put("metadata", request.getMetadata());
        
        return httpClient.post("/payments/collect", payload,
            new com.google.gson.reflect.TypeToken<ApiResponse<PaymentResponse>>(){}.getType());
    }
    
    public ApiResponse<PaymentResponse> getStatus(String reference) throws RwandaPayException {
        if (reference == null || reference.isEmpty()) {
            throw new RwandaPayException.ValidationException("Payment reference is required");
        }
        return httpClient.get("/payments/" + reference,
            new com.google.gson.reflect.TypeToken<ApiResponse<PaymentResponse>>(){}.getType());
    }
    
    public ApiResponse<PaymentResponse> refund(String reference, Double amount, String reason) throws RwandaPayException {
        if (reference == null || reference.isEmpty()) {
            throw new RwandaPayException.ValidationException("Payment reference is required");
        }
        
        Map<String, Object> payload = new HashMap<>();
        if (amount != null) payload.put("amount", amount);
        if (reason != null) payload.put("reason", reason);
        
        return httpClient.post("/payments/" + reference + "/refund", payload,
            new com.google.gson.reflect.TypeToken<ApiResponse<PaymentResponse>>(){}.getType());
    }
}