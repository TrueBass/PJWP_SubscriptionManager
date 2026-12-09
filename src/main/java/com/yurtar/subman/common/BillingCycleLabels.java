package com.yurtar.subman.common;

import com.yurtar.subman.model.BillingCycle;

// Texts for billing cycles, kept out of the model so it stays the same as in the API.
public class BillingCycleLabels {

  // "Monthly" / "Yearly"
  public static String name(BillingCycle cycle) {
    return cycle == BillingCycle.YEARLY ? "Yearly" : "Monthly";
  }

  // "month" / "year", for "$9.99 / month"
  public static String unit(BillingCycle cycle) {
    return cycle == BillingCycle.YEARLY ? "year" : "month";
  }
}
