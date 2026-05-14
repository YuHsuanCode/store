package com.yuhsuan.store.account;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "customer_order_lines")
public class CustomerOrderLine {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "customer_order_id", nullable = false)
  private CustomerOrder customerOrder;

  @Column(name = "product_id", nullable = false, length = 64)
  private String productId;

  @Column(name = "product_name", nullable = false, length = 255)
  private String productName;

  @Column(nullable = false)
  private int quantity;

  @Column(name = "unit_price_usd", nullable = false, precision = 12, scale = 2)
  private BigDecimal unitPriceUsd;

  public Long getId() {
    return id;
  }

  public CustomerOrder getCustomerOrder() {
    return customerOrder;
  }

  public void setCustomerOrder(CustomerOrder customerOrder) {
    this.customerOrder = customerOrder;
  }

  public String getProductId() {
    return productId;
  }

  public void setProductId(String productId) {
    this.productId = productId;
  }

  public String getProductName() {
    return productName;
  }

  public void setProductName(String productName) {
    this.productName = productName;
  }

  public int getQuantity() {
    return quantity;
  }

  public void setQuantity(int quantity) {
    this.quantity = quantity;
  }

  public BigDecimal getUnitPriceUsd() {
    return unitPriceUsd;
  }

  public void setUnitPriceUsd(BigDecimal unitPriceUsd) {
    this.unitPriceUsd = unitPriceUsd;
  }
}
