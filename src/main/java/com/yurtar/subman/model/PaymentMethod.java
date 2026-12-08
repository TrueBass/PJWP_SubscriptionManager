package com.yurtar.subman.model;

import java.util.UUID;

// Same fields as PaymentMethodDto in the API (GET /pays/all, GET /pays/{id}).
// lastFourDigits is null for methods without a card number (PayPal, cash...).
public record PaymentMethod(
        UUID id,
        String label,
        PaymentMethodType type,
        String lastFourDigits
) {}
