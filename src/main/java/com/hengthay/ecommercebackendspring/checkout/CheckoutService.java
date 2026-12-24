package com.hengthay.ecommercebackendspring.checkout;

import com.hengthay.ecommercebackendspring.carts.*;
import com.hengthay.ecommercebackendspring.orders.Order;
import com.hengthay.ecommercebackendspring.orders.OrderRepository;
import com.hengthay.ecommercebackendspring.orders.PaymentStatus;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.AccessDeniedException;

@Service
@AllArgsConstructor
public class CheckoutService {

    private static final Logger log = LoggerFactory.getLogger(CheckoutService.class);

    private final OrderRepository orderRepository;
    private final PaymentGateway paymentGateway;
    private final CheckoutTxService checkoutTxService; // Small service for hold transactional

    public CheckoutResponse checkout(CheckoutRequest request) throws AccessDeniedException {
        // Reserve stock
        Order order = checkoutTxService.createOrderAndReserveStock(request);

        try {
            // External payment call
            CheckoutSession session = paymentGateway.createCheckoutSession(order);

            // Clear cart
            checkoutTxService.clearCartSafely(request.getCartId());

            return new CheckoutResponse(order.getId(), session.getCheckoutUrl());
        } catch (PaymentException ex) {
            // mark order as failed or canceled to restore stock and clear order
            checkoutTxService.cancelOrderAndRestoreStock(order.getId());
            throw ex;
        }
    }

    // Webhook
    @Transactional
    public void handleWebhookEvent(WebhookRequest request) {
        paymentGateway
                .parseWebhookRequest(request)
                .ifPresent(paymentResult -> {
                    var order = orderRepository.findById(paymentResult.getOrderId()).orElseThrow();

                    if (order.getPaymentStatus() == PaymentStatus.PAID) {
                        return; // never downgrade a paid order
                    }

                    order.setPaymentStatus(paymentResult.getPaymentStatus());
                    orderRepository.save(order);
                });
    }
}
