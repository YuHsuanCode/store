package com.yuhsuan.store;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service("stripe")
public class StripePaymentService implements PaymentService {

  private static final Logger log = LoggerFactory.getLogger(StripePaymentService.class);

  @Value("${store.stripe.secret-key:}")
  private String secretKey;

  @Override
  public void processPayment(double amount) {
    log.info(
        "Processing Stripe payment for {} USD (API key configured: {})",
        amount,
        !secretKey.isBlank());
  }
}
