package com.instabuy.payment.gateway;

import com.instabuy.payment.entity.Payment;

public interface PaymentGateway {
    String processPayment(Payment payment);
    String refundPayment(String transactionId, Double amount);
    boolean verifyPayment(String transactionId);
}
