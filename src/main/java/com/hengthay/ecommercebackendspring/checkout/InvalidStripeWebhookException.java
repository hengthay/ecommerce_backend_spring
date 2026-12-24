package com.hengthay.ecommercebackendspring.checkout;

public class InvalidStripeWebhookException extends RuntimeException {
    public InvalidStripeWebhookException(String message) {
        super(message);
    }

    public InvalidStripeWebhookException(String message, Throwable cause) {
        super(message, cause);
    }
}
