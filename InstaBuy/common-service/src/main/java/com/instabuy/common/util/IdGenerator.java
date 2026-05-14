package com.instabuy.common.util;

import java.util.UUID;

public class IdGenerator {
    
    public static String generateOrderId() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    public static String generateTransactionId() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    public static String generatePaymentId() {
        return "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    public static String generateInventoryMovementId() {
        return "MOV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    public static String generateUUID() {
        return UUID.randomUUID().toString();
    }
}
