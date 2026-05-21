package com.rwandapay.examples;

import com.rwandapay.RwandaPayClient;
import com.rwandapay.model.*;
import java.util.HashMap;
import java.util.Map;

public class BasicExample {
    public static void main(String[] args) {
        // Initialize client
        RwandaPayClient client = new RwandaPayClient("sk_test_your_api_key", true);
        
        try {
            // 1. Get balance
            System.out.println("=== Getting Balance ===");
            var balance = client.getBalance();
            System.out.println("Balance: " + balance.getData().get("balance") + " RWF\n");
            
            // 2. Create checkout session
            System.out.println("=== Creating Checkout ===");
            var customer = CheckoutSession.CheckoutCustomer.builder()
                .name("John Doe")
                .email("john@example.com")
                .phone("0788123456")
                .build();
            
            var checkout = client.getCheckout().initialize(
                5000, "ORDER-" + System.currentTimeMillis(), customer,
                "RWF", "https://yourdomain.com/success", null, "Payment for Order", null
            );
            System.out.println("Payment URL: " + checkout.getData().getPaymentUrl());
            System.out.println("Session ID: " + checkout.getData().getSessionId() + "\n");
            
            // 3. Direct payment
            System.out.println("=== Direct Payment ===");
            var paymentRequest = PaymentRequest.builder()
                .amount(1000)
                .phone("0788123456")
                .network("MTN")
                .reference("PAY-" + System.currentTimeMillis())
                .build();
            
            var payment = client.getPayments().collect(paymentRequest);
            System.out.println("Payment Reference: " + payment.getData().getReference());
            System.out.println("Status: " + payment.getData().getStatus() + "\n");
            
            // 4. List transactions
            System.out.println("=== Recent Transactions ===");
            var transactions = client.getTransactions().list(1, 5, null, null, null);
            System.out.println("Total: " + transactions.getData().get("total"));
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}