package com.yuhsuan.store;

import com.yuhsuan.store.account.AppUser;
import com.yuhsuan.store.account.CustomerOrderService;
import com.yuhsuan.store.domain.Cart;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;
/*
CheckoutService is a service that completes the checkout process.
It is a singleton bean that is injected into the StoreController.

@Serivce marks the class as a Spring bean that is managed by the Spring container.
It is used to inject the CheckoutService into the StoreController.

Spring injects a map whose keys are bean names(paypal,stripe)
and values are the corresponding PaymentService beans.
--> dependency injection
*/
@Service
public class CheckoutService {

  private final Map<String, PaymentService> paymentServices;
  private final CustomerOrderService customerOrderService;

  public CheckoutService(
      Map<String, PaymentService> paymentServices, CustomerOrderService customerOrderService) {
    this.paymentServices = paymentServices;
    this.customerOrderService = customerOrderService;
  }

  public void completeOrder(String paymentProvider, Cart cart, AppUser buyer) {
    if (cart.isEmpty()) {
      throw new IllegalStateException("Cart is empty.");
    }
    //Locale.ROOT is the default locale, which is the root locale.
    String key = paymentProvider.toLowerCase(Locale.ROOT);
    PaymentService service = paymentServices.get(key);
    if (service == null) {
      throw new IllegalArgumentException("Unsupported payment method: " + paymentProvider);
    }
    //convert the total from BigDecimalto a double
    double total = cart.totalUsd().doubleValue();
    service.processPayment(total);
    customerOrderService.recordOrder(buyer, cart, paymentProvider);
    cart.clear();
  }
}
