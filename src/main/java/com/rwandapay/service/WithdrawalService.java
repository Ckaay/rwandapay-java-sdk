package com.rwandapay.service;

import com.rwandapay.http.HttpClient;
import com.rwandapay.model.ApiResponse;
import com.rwandapay.model.PaymentResponse;
import com.rwandapay.model.WithdrawalRequest;
import com.rwandapay.exception.RwandaPayException;
import lombok.RequiredArgsConstructor;
import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class WithdrawalService {
    private final HttpClient httpClient;
    
    public ApiResponse<PaymentResponse> create(WithdrawalRequest request) throws RwandaPayException {
        if (request.getAmount() < 10000) {
            throw new RwandaPayException.ValidationException("Minimum withdrawal amount is 10,000 RWF");
        }
        if (request.getAmount() > 1000000) {
            throw new RwandaPayException.ValidationException("Maximum withdrawal amount is 1,000,000 RWF");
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
        
        return httpClient.post("/withdrawals", payload,
            new com.google.gson.reflect.TypeToken<ApiResponse<PaymentResponse>>(){}.getType());
    }
    
    public ApiResponse<PaymentResponse> getStatus(String reference) throws RwandaPayException {
        if (reference == null || reference.isEmpty()) {
            throw new RwandaPayException.ValidationException("Withdrawal reference is required");
        }
        return httpClient.get("/withdrawals/" + reference,
            new com.google.gson.reflect.TypeToken<ApiResponse<PaymentResponse>>(){}.getType());
    }
}