package com.hengthay.ecommercebackendspring.checkout;

import com.hengthay.ecommercebackendspring.orders.Order;
import com.hengthay.ecommercebackendspring.orders.OrderItem;
import com.hengthay.ecommercebackendspring.orders.PaymentStatus;
import com.stripe.exception.EventDataObjectDeserializationException;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.RoundingMode;
import java.util.Optional;
import java.util.UUID;

@Service
public class StripePaymentService implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(StripePaymentService.class);

    @Value("${websiteUrl}")
    private String websiteUrl;

    @Value("${stripe.webhookSecretKey}")
    private String webhookSecretKey;

    @Override
    public CheckoutSession createCheckoutSession(Order order) {
        try {
            // Create Session Checkout
            var builder = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT) // set type to payment
                    .setSuccessUrl(websiteUrl + "/checkout-success?orderId=" + order.getId()) // set success url
                    .setCancelUrl(websiteUrl + "/checkout-cancel") // set cancel payment
                    .putMetadata("order_id", order.getId().toString()) // for checkout.session.completed
                    .setPaymentIntentData(
                            SessionCreateParams.PaymentIntentData.builder()
                                    .putMetadata("order_id", order.getId().toString())
                                    .build()
                    ); // set payment intent if it successfully paid

            order.getItems().forEach((item) -> {
                var lineItem = createLineItem(item);
                // add each item to builder payment we just created above
                builder.addLineItem(lineItem);
            });

            // this will return the session create parameter for checkout session
            var session = Session.create(builder.build());

            return new CheckoutSession(session.getUrl());
        } catch (StripeException ex) {
            log.error(ex.getMessage());
            throw new PaymentException();
        }
    }

    @Override
    public Optional<PaymentResult> parseWebhookRequest(WebhookRequest request) {
        var payload = request.getPayload();
        var signature = request.getHeaders();

        if (signature == null || signature.isBlank()) {
            throw new InvalidStripeWebhookException("Missing Stripe-Signature header");
        }

        Event event;
        try {
            event = Webhook.constructEvent(payload, signature, webhookSecretKey);
        } catch (SignatureVerificationException e) {
            log.warn("Stripe signature verification failed: {}", e.getMessage());
            throw new InvalidStripeWebhookException("Invalid signature", e);
        }

        log.info("Stripe event received: id={} type={}", event.getId(), event.getType());

        log.info("secret prefix={} length={}",
                webhookSecretKey.substring(0, 8), webhookSecretKey.length());

        return switch (event.getType()) {
            case "payment_intent.succeeded" ->
                    Optional.of(new PaymentResult(extractOrderId(event), PaymentStatus.PAID));
            case "payment_intent.payment_failed" ->
                    Optional.of(new PaymentResult(extractOrderId(event), PaymentStatus.FAILED));
            default -> Optional.empty();
        };
    }


    private UUID extractOrderId(Event event) {

        // Attempt safe deserialization first, fallback to unsafe if API versions mismatch
        var stripeObject = event.getDataObjectDeserializer().getObject().orElseGet(() ->
                {
                    try {
                        return event.getDataObjectDeserializer().deserializeUnsafe();
                    } catch (EventDataObjectDeserializationException e) {
                        throw new RuntimeException(e);
                    }
                }
        );
        if (!(stripeObject instanceof PaymentIntent paymentIntent)) {
            throw new IllegalArgumentException(
                    "Expected PaymentIntent, got: " + stripeObject.getClass().getSimpleName()
            );
        }

        String orderId = paymentIntent.getMetadata().get("order_id");
        System.out.println("order_id: " + orderId);
        if (orderId == null || orderId.isBlank()) {
            throw new InvalidStripeWebhookException("Missing order_id in PaymentIntent metadata");
        }

        return UUID.fromString(orderId.trim());
    }

    // To set each line item mean each row of product that got ordered
    private SessionCreateParams.LineItem createLineItem(OrderItem item) {
        return SessionCreateParams.LineItem.builder()
                .setQuantity(Long.valueOf(item.getQuantity()))
                .setPriceData(createPriceData(item)).build();
    }

    // To set individual product price for each ordered as USD
    private SessionCreateParams.LineItem.PriceData createPriceData(OrderItem item) {
        return SessionCreateParams.LineItem.PriceData.builder()
                .setCurrency("usd")
                .setUnitAmount(
                        item.getPriceAtPurchase().movePointRight(2)
                                .setScale(0, RoundingMode.HALF_UP).longValueExact())
                .setProductData(createProductData(item))
                .build();
    }

    // To set individual product title to order
    private SessionCreateParams.LineItem.PriceData.ProductData createProductData(OrderItem item) {
        return SessionCreateParams.LineItem.PriceData.ProductData.builder()
                .setName(item.getProduct().getTitle())
                .build();
    }
}
