package com.yuhsuan.store.account;

import com.yuhsuan.store.domain.Cart;
import com.yuhsuan.store.domain.CartLine;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerOrderService {

  private final CustomerOrderRepository customerOrderRepository;
  private final AppUserRepository appUserRepository;

  public CustomerOrderService(
      CustomerOrderRepository customerOrderRepository, AppUserRepository appUserRepository) {
    this.customerOrderRepository = customerOrderRepository;
    this.appUserRepository = appUserRepository;
  }

  @Transactional
  public void recordOrder(AppUser buyer, Cart cart, String paymentMethod) {
    if (cart.isEmpty()) {
      return;
    }
    AppUser managed = appUserRepository.getReferenceById(buyer.getId());
    CustomerOrder order = new CustomerOrder();
    order.setAppUser(managed);
    order.setTotalUsd(cart.totalUsd());
    order.setPaymentMethod(paymentMethod);
    for (CartLine line : cart.lines()) {
      CustomerOrderLine ol = new CustomerOrderLine();
      ol.setProductId(line.product().id());
      ol.setProductName(line.product().name());
      ol.setQuantity(line.quantity());
      ol.setUnitPriceUsd(line.product().priceUsd());
      order.addLine(ol);
    }
    customerOrderRepository.save(order);
  }

  @Transactional(readOnly = true)
  public List<CustomerOrder> ordersForEmail(String email) {
    AppUser user =
        appUserRepository
            .findByEmailIgnoreCase(email.strip().toLowerCase(Locale.ROOT))
            .orElseThrow();
    return customerOrderRepository.findByAppUserOrderByPlacedAtDesc(user);
  }
}
