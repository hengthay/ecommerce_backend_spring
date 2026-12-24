package com.hengthay.ecommercebackendspring.checkout;

import com.hengthay.ecommercebackendspring.orders.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@AllArgsConstructor
@Getter
public class PaymentResult {
    private UUID orderId;
    private PaymentStatus paymentStatus;
}
