package com.rwandapay.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PaymentRequest {
    private double amount;
    private String phone;
    private String network; // MTN or Airtel
    private String reference;
    private Object metadata;
}