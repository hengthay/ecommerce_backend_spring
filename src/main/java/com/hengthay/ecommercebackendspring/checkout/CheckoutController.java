package com.hengthay.ecommercebackendspring.checkout;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;

@RestController
@AllArgsConstructor
@RequestMapping("/api/checkout")
public class CheckoutController {

    private static final Logger log = LoggerFactory.getLogger(CheckoutController.class);

    private final CheckoutService checkoutService;

    @PostMapping
    public CheckoutResponse checkout(
            @Valid @RequestBody CheckoutRequest request
    ) throws AccessDeniedException {
        var checkout = checkoutService.checkout(request);

        return new CheckoutResponse(checkout.getOrderId(), checkout.getCheckoutUrl());
    }

    @PostMapping("/webhook")
    public void handleWebhook(
            @RequestHeader("Stripe-Signature") String signature,
            @RequestBody String payload) {
        log.info("payload length={}", payload.length());
        checkoutService.handleWebhookEvent(new WebhookRequest(signature, payload));
    }
}
