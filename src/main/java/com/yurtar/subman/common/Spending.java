package com.yurtar.subman.common;

import com.yurtar.subman.model.BillingCycle;
import com.yurtar.subman.model.Subscription;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

// How much subscriptions cost per month / year. Used by the home card and the subscriptions page,
// so both show the same numbers.
public class Spending {

  private static final BigDecimal MONTHS = BigDecimal.valueOf(12);

  // yearly subs count as price / 12
  public static BigDecimal monthlyPrice(Subscription s) {
    if (s.billingCycle() == BillingCycle.YEARLY) {
      return s.price().divide(MONTHS, 2, RoundingMode.HALF_UP);
    }
    return s.price();
  }

  public static BigDecimal monthlyTotal(List<Subscription> subs) {
    BigDecimal total = BigDecimal.ZERO;
    for (Subscription s : subs) {
      total = total.add(monthlyPrice(s));
    }
    return total.setScale(2, RoundingMode.HALF_UP);
  }

  // monthly subs count as price * 12. Not monthlyTotal * 12, that would add up the rounding of yearly subs
  public static BigDecimal yearlyTotal(List<Subscription> subs) {
    BigDecimal total = BigDecimal.ZERO;
    for (Subscription s : subs) {
      total = total.add(s.billingCycle() == BillingCycle.YEARLY ? s.price() : s.price().multiply(MONTHS));
    }
    return total.setScale(2, RoundingMode.HALF_UP);
  }
}
