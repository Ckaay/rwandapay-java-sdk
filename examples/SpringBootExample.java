package com.rwandapay.examples;

import com.rwandapay.RwandaPayClient;
import com.rwandapay.model.CheckoutSession;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    
    private final RwandaPayClient rwandapay;
    
    public PaymentController() {
        this.rwandapay = new RwandaPayClient("sk_live_your_api_key", false);
    }
    
    @PostMapping("/checkout")
    public ResponseEntity<?> createCheckout(@RequestBody CheckoutRequest request) {
        try {
            var customer = CheckoutSession.CheckoutCustomer.builder()
                .name(request.getCustomerName())
                .email(request.getCustomerEmail())
                .phone(request.getCustomerPhone())
                .build();
            
            var checkout = rwandapay.getCheckout().initialize(
                request.getAmount(),
                "ORDER-" + System.currentTimeMillis(),
                customer,
                "RWF",
                request.getRedirectUrl(),
                null,
                request.getDescription(),
                null
            );
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "payment_url", checkout.getData().getPaymentUrl()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }
    
    @GetMapping("/balance")
    public ResponseEntity<?> getBalance() {
        try {
            var balance = rwandapay.getBalance();
            return ResponseEntity.ok(Map.of(
                "success", true,
                "balance", balance.getData()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }
}