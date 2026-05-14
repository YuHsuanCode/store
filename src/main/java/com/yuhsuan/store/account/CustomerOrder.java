package com.yuhsuan.store.account;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customer_orders")
public class CustomerOrder {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(name = "app_user_id", nullable = false)
  private AppUser appUser;

  @Column(name = "placed_at", nullable = false)
  private Instant placedAt = Instant.now();

  @Column(name = "total_usd", nullable = false, precision = 12, scale = 2)
  private BigDecimal totalUsd;

  @Column(name = "payment_method", nullable = false, length = 32)
  private String paymentMethod;

  @OneToMany(mappedBy = "customerOrder", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<CustomerOrderLine> lines = new ArrayList<>();

  public Long getId() {
    return id;
  }

  public AppUser getAppUser() {
    return appUser;
  }

  public void setAppUser(AppUser appUser) {
    this.appUser = appUser;
  }

  public Instant getPlacedAt() {
    return placedAt;
  }

  public void setPlacedAt(Instant placedAt) {
    this.placedAt = placedAt;
  }

  public BigDecimal getTotalUsd() {
    return totalUsd;
  }

  public void setTotalUsd(BigDecimal totalUsd) {
    this.totalUsd = totalUsd;
  }

  public String getPaymentMethod() {
    return paymentMethod;
  }

  public void setPaymentMethod(String paymentMethod) {
    this.paymentMethod = paymentMethod;
  }

  public List<CustomerOrderLine> getLines() {
    return lines;
  }

  public void addLine(CustomerOrderLine line) {
    lines.add(line);
    line.setCustomerOrder(this);
  }
}
