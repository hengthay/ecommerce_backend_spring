package com.hengthay.ecommercebackendspring.checkout;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<Void> handleWebhook(
            @RequestHeader("Stripe-Signature") String signature,
            @RequestBody String payload) {
        log.info("payload length={}", payload.length());

        WebhookRequest request = new WebhookRequest(signature, payload);

        checkoutService.handleWebhookEvent(request);

        return ResponseEntity.ok().build();
    }
}
