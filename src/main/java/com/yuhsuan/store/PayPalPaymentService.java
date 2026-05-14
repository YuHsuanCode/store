package com.yuhsuan.store;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
/*
PayPalPaymentService processes payments using PayPal.
Spring registers this class as a bean.
paypal string is the bean name, which is the key in Map<String, PaymentService> that CheckoutService uses.
*/
@Service("paypal")
public class PayPalPaymentService implements PaymentService {

  private static final Logger log = LoggerFactory.getLogger(PayPalPaymentService.class);

  @Value("${store.paypal.client-id:}")
  private String clientId;

  @Override
  public void processPayment(double amount) {
    log.info("Processing PayPal payment for {} USD (client-id configured: {})", amount, !clientId.isBlank());
  }
}
 