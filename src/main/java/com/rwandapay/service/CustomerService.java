package com.rwandapay.service;

import com.rwandapay.http.HttpClient;
import com.rwandapay.model.ApiResponse;
import com.rwandapay.model.Customer;
import com.rwandapay.exception.RwandaPayException;
import lombok.RequiredArgsConstructor;
import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class CustomerService {
    private final HttpClient httpClient;
    
    public ApiResponse<Customer> create(Customer customer) throws RwandaPayException {
        if (customer.getName() == null || customer.getName().isEmpty()) {
            throw new RwandaPayException.ValidationException("Customer name is required");
        }
        if (customer.getEmail() == null || customer.getEmail().isEmpty()) {
            throw new RwandaPayException.ValidationException("Customer email is required");
        }
        if (customer.getPhone() == null || customer.getPhone().isEmpty()) {
            throw new RwandaPayException.ValidationException("Customer phone is required");
        }
        
        Map<String, Object> payload = new HashMap<>();
        payload.put("name", customer.getName());
        payload.put("email", customer.getEmail());
        payload.put("phone", customer.getPhone());
        if (customer.getMetadata() != null) payload.put("metadata", customer.getMetadata());
        
        return httpClient.post("/customers", payload,
            new com.google.gson.reflect.TypeToken<ApiResponse<Customer>>(){}.getType());
    }
    
    public ApiResponse<Customer> get(Long customerId) throws RwandaPayException {
        if (customerId == null) {
            throw new RwandaPayException.ValidationException("Customer ID is required");
        }
        return httpClient.get("/customers/" + customerId,
            new com.google.gson.reflect.TypeToken<ApiResponse<Customer>>(){}.getType());
    }
    
    public ApiResponse<Map<String, Object>> list(int page, int limit) throws RwandaPayException {
        Map<String, String> params = new HashMap<>();
        params.put("page", String.valueOf(page));
        params.put("limit", String.valueOf(limit));
        
        return httpClient.get("/customers", params,
            new com.google.gson.reflect.TypeToken<ApiResponse<Map<String, Object>>>(){}.getType());
    }
    
    public ApiResponse<Customer> update(Long customerId, Customer customer) throws RwandaPayException {
        if (customerId == null) {
            throw new RwandaPayException.ValidationException("Customer ID is required");
        }
        
        Map<String, Object> payload = new HashMap<>();
        if (customer.getName() != null) payload.put("name", customer.getName());
        if (customer.getEmail() != null) payload.put("email", customer.getEmail());
        if (customer.getPhone() != null) payload.put("phone", customer.getPhone());
        if (customer.getMetadata() != null) payload.put("metadata", customer.getMetadata());
        
        return httpClient.put("/customers/" + customerId, payload,
            new com.google.gson.reflect.TypeToken<ApiResponse<Customer>>(){}.getType());
    }
    
    public ApiResponse<Void> delete(Long customerId) throws RwandaPayException {
        if (customerId == null) {
            throw new RwandaPayException.ValidationException("Customer ID is required");
        }
        return httpClient.delete("/customers/" + customerId,
            new com.google.gson.reflect.TypeToken<ApiResponse<Void>>(){}.getType());
    }
}