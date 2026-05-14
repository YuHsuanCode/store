package com.yuhsuan.store;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class StoreApplication {

  public static void main(String[] args) {

    // //SpringApplication.run(StoreApplication.class, args);
    // //var orderService = new OrderService();
    // //orderService.setPaymentService(new PayPalPaymentService());
    // ApplicationContext context = SpringApplication.run(StoreApplication.class);
    // var orderService = context.getBean(OrderService.class);
    // //var orderService = new OrderService(new PayPalPaymentService());
    // orderService.placeOrder();
    SpringApplication.run(StoreApplication.class, args);

  }
}
