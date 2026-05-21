package com.rwandapay.model;

import com.google.gson.annotations.SerializedName;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Transaction {
    private Long id;
    private String reference;
    private double amount;
    private double fee;
    
    @SerializedName("net_amount")
    private double netAmount;
    
    private String currency;
    private String status;
    private String type;
    
    @SerializedName("payment_method")
    private String paymentMethod;
    
    @SerializedName("customer_name")
    private String customerName;
    
    @SerializedName("customer_email")
    private String customerEmail;
    
    @SerializedName("customer_phone")
    private String customerPhone;
    
    @SerializedName("created_at")
    private String createdAt;
    
    @SerializedName("updated_at")
    private String updatedAt;
    
    @SerializedName("completed_at")
    private String completedAt;
}