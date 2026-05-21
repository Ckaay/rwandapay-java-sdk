package com.rwandapay.model;

import com.google.gson.annotations.SerializedName;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentResponse {
    private String reference;
    private double amount;
    private String status;
    private Double fee;
    
    @SerializedName("net_amount")
    private Double netAmount;
    
    @SerializedName("payment_url")
    private String paymentUrl;
}