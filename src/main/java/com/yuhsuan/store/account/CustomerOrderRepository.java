package com.yuhsuan.store.account;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

  @EntityGraph(attributePaths = "lines")
  List<CustomerOrder> findByAppUserOrderByPlacedAtDesc(AppUser appUser);
}
