package com.yuhsuan.store.domain;

import java.math.BigDecimal;
/*
CartLine is a line item in a cart. It contains a product and a quantity.
Calculate the line total.
*/
public record CartLine(Product product, int quantity) {

  public BigDecimal lineTotal() {
    return product.priceUsd().multiply(BigDecimal.valueOf(quantity));
  }
}
