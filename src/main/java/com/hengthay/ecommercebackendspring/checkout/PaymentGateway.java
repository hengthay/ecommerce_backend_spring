package com.hengthay.ecommercebackendspring.checkout;

import com.hengthay.ecommercebackendspring.orders.Order;

import java.util.Optional;

public interface PaymentGateway {
    CheckoutSession createCheckoutSession(Order order);
    Optional<PaymentResult> parseWebhookRequest(WebhookRequest request);
}
