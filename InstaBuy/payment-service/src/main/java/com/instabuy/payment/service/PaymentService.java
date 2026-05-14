package com.instabuy.payment.service;

import com.instabuy.common.constant.PaymentStatus;
import com.instabuy.common.dto.PaymentRequest;
import com.instabuy.common.exception.PaymentProcessingException;
import com.instabuy.common.exception.ResourceNotFoundException;
import com.instabuy.payment.entity.Payment;
import com.instabuy.payment.gateway.PaymentGateway;
import com.instabuy.payment.gateway.StripePaymentGateway;
import com.instabuy.payment.gateway.PayPalPaymentGateway;
import com.instabuy.payment.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class PaymentService {
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private StripePaymentGateway stripePaymentGateway;
    
    @Autowired
    private PayPalPaymentGateway paypalPaymentGateway;

    @Transactional
    public Payment processPayment(PaymentRequest request) {
        // Create payment record
        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setCustomerId(request.getCustomerId());
        payment.setAmount(request.getAmount());
        payment.setPaymentGateway(request.getPaymentGateway());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setStatus(PaymentStatus.PROCESSING);
        
        Payment savedPayment = paymentRepository.save(payment);

        try {
            // Select payment gateway
            PaymentGateway gateway = selectPaymentGateway(request.getPaymentGateway());
            
            // Process payment
            String transactionId = gateway.processPayment(savedPayment);
            
            // Update payment with transaction ID
            savedPayment.setTransactionId(transactionId);
            savedPayment.setStatus(PaymentStatus.SUCCESS);
            
            return paymentRepository.save(savedPayment);
        } catch (Exception e) {
            savedPayment.setStatus(PaymentStatus.FAILED);
            paymentRepository.save(savedPayment);
            throw new PaymentProcessingException("Payment processing failed: " + e.getMessage());
        }
    }

    @Transactional
    public Payment refundPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
        
        if (!payment.getStatus().equals(PaymentStatus.SUCCESS)) {
            throw new PaymentProcessingException("Cannot refund a payment that is not successful");
        }

        try {
            // Select payment gateway
            PaymentGateway gateway = selectPaymentGateway(payment.getPaymentGateway());
            
            // Process refund
            gateway.refundPayment(payment.getTransactionId(), payment.getAmount());
            
            // Update payment status
            payment.setStatus(PaymentStatus.REFUNDED);
            return paymentRepository.save(payment);
        } catch (Exception e) {
            throw new PaymentProcessingException("Refund processing failed: " + e.getMessage());
        }
    }

    public Payment getPayment(Long paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
    }

    public Payment getPaymentByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found for order"));
    }

    public List<Payment> getPaymentsByCustomer(Long customerId) {
        return paymentRepository.findByCustomerId(customerId);
    }

    public List<Payment> getPaymentsByStatus(String status) {
        return paymentRepository.findByStatus(status);
    }

    private PaymentGateway selectPaymentGateway(String gatewayName) {
        if ("STRIPE".equalsIgnoreCase(gatewayName)) {
            return stripePaymentGateway;
        } else if ("PAYPAL".equalsIgnoreCase(gatewayName)) {
            return paypalPaymentGateway;
        } else {
            throw new PaymentProcessingException("Unsupported payment gateway: " + gatewayName);
        }
    }
}
