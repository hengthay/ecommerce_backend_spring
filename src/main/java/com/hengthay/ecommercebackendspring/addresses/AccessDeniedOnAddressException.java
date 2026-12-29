package com.hengthay.ecommercebackendspring.addresses;

public class AccessDeniedOnAddressException extends RuntimeException {
    public AccessDeniedOnAddressException(String message) {
        super(message);
    }
}
