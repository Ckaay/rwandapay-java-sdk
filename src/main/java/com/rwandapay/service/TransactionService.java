package com.rwandapay.service;

import com.rwandapay.http.HttpClient;
import com.rwandapay.model.ApiResponse;
import com.rwandapay.model.Transaction;
import com.rwandapay.exception.RwandaPayException;
import lombok.RequiredArgsConstructor;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class TransactionService {
    private final HttpClient httpClient;
    
    public ApiResponse<Map<String, Object>> list(int page, int limit, String status, String fromDate, String toDate) throws RwandaPayException {
        Map<String, String> params = new HashMap<>();
        params.put("page", String.valueOf(page));
        params.put("limit", String.valueOf(limit));
        
        if (status != null) params.put("status", status);
        if (fromDate != null) params.put("from_date", fromDate);
        if (toDate != null) params.put("to_date", toDate);
        
        return httpClient.get("/transactions", params,
            new com.google.gson.reflect.TypeToken<ApiResponse<Map<String, Object>>>(){}.getType());
    }
    
    public ApiResponse<Transaction> find(String reference) throws RwandaPayException {
        if (reference == null || reference.isEmpty()) {
            throw new RwandaPayException.ValidationException("Transaction reference is required");
        }
        return httpClient.get("/transactions/" + reference,
            new com.google.gson.reflect.TypeToken<ApiResponse<Transaction>>(){}.getType());
    }
}