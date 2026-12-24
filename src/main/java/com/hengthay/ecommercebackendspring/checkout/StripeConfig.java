package com.hengthay.ecommercebackendspring.checkout;

import com.stripe.Stripe;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StripeConfig {
    // Get the secretKey from application.yaml
    @Value("${stripe.secretKey}")
    private String secretKey;

    // Tell spring to call this method when this bean is created
    // Set the stripe key
    @PostConstruct
    public void init() {
        Stripe.apiKey = this.secretKey;
    }
}
