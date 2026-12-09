package com.yurtar.subman.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

// First fields are the same as SubscriptionDto in the API (GET /subs).
// The last ones are only in the app (local database), sync with the API skips them.
public record Subscription(
        UUID id,
        String title,
        String plan, // optional, null = no plan
        BigDecimal price,
        BillingCycle billingCycle,
        LocalDate nextBillingDate,
        UUID paymentMethodId,

        // UI only
        String color,
        boolean pinned
) {}
