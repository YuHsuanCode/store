package com.yuhsuan.store.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
/*
Cart is an in-memory cart for a brwser session.
It stores one line per product id.
Add a product, list all lines, compute the total and clear after checkout.

LinkedHashMap keeps entries in inserton order.
use BigDecimal to avoid floating point precision issues.
*/
public class Cart {

  private final Map<String, CartLine> linesByProductId = new LinkedHashMap<>();

  public void add(Product product, int quantity) {
    if (quantity <= 0) {
      return;
    }

    //Map.merge: merge the existing and incoming
    linesByProductId.merge(
        product.id(),
        new CartLine(product, quantity),
        (existing, incoming) ->
            new CartLine(product, existing.quantity() + incoming.quantity()));
  }

  public void clear() {
    linesByProductId.clear();
  }

  public boolean isEmpty() {
    return linesByProductId.isEmpty();
  }

  //a copy of the line list, not the original list
  public List<CartLine> lines() {
    return new ArrayList<>(linesByProductId.values());
  }

  public BigDecimal totalUsd() {
    return linesByProductId.values().stream()
        //use the method lineTotal on class CartLine
        //map the line to the line total, 
        .map(CartLine::lineTotal)
        //then reduce the list to a single total by adding them up
        .reduce(BigDecimal.ZERO, BigDecimal::add);
  }
}
