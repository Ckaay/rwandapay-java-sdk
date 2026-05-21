package com.rwandapay;

import com.rwandapay.config.RwandaPayConfig;
import com.rwandapay.http.HttpClient;
import com.rwandapay.service.*;
import com.rwandapay.exception.RwandaPayException;
import com.rwandapay.model.ApiResponse;
import lombok.Getter;

@Getter
public class RwandaPayClient {
    private final CheckoutService checkout;
    private final PaymentService payments;
    private final TransactionService transactions;
    private final CustomerService customers;
    private final WithdrawalService withdrawals;
    private final HttpClient httpClient;
    private final RwandaPayConfig config;
    
    public RwandaPayClient(String apiKey) {
        this(RwandaPayConfig.builder()
            .apiKey(apiKey)
            .sandbox(true)
            .build());
    }
    
    public RwandaPayClient(String apiKey, boolean sandbox) {
        this(RwandaPayConfig.builder()
            .apiKey(apiKey)
            .sandbox(sandbox)
            .build());
    }
    
    public RwandaPayClient(RwandaPayConfig config) {
        this.config = config;
        this.httpClient = new HttpClient(config);
        this.checkout = new CheckoutService(httpClient);
        this.payments = new PaymentService(httpClient);
        this.transactions = new TransactionService(httpClient);
        this.customers = new CustomerService(httpClient);
        this.withdrawals = new WithdrawalService(httpClient);
    }
    
    public ApiResponse<Map<String, Object>> getBalance() throws RwandaPayException {
        return httpClient.get("/payments/balance",
            new com.google.gson.reflect.TypeToken<ApiResponse<Map<String, Object>>>(){}.getType());
    }
}