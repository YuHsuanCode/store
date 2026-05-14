package com.yuhsuan.store;
/*
An interface is a contract "anyything that can take a payment must implement processPayment(amount)"
multiple real implementations.
one place decide which one to use.
easier to extend and change.
*/
public interface PaymentService {
  void processPayment(double amount);
}
