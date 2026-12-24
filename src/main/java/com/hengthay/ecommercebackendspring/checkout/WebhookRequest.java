package com.hengthay.ecommercebackendspring.checkout;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class WebhookRequest {
    private String headers;
    private String payload;
}
