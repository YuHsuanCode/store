package com.yuhsuan.store;

import com.yuhsuan.store.domain.Product;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/*
CatalogService is a service that provides the catalog of products.
It is a singleton bean that is injected into the StoreController.
It is used to get all products and find a product by id.

@Serivce marks the class as a Spring bean that is managed by the Spring container.
It is used to inject the CatalogService into the StoreController.
*/
@Service
public class CatalogService {
  private static final List<Product> PRODUCTS =
      List.of(
          new Product(
              "cannoli",
              "Cannoli",
              "Crisp shells filled with sweet ricotta and dark chocolate chips.",
              new BigDecimal("5.50"),
              "/images/cannoli.svg"),
          new Product(
              "bread",
              "Brioche Loaf",
              "Buttery pull-apart brioche — perfect with coffee or tea.",
              new BigDecimal("6.00"),
              "/images/brioche.svg"),
          new Product(
              "macaron",
              "Macaron",
              "Box of four: pistachio, raspberry, chocolate, rose.",
              new BigDecimal("12.00"),
              "/images/macaron.svg"));

  //allProducts:return all products for the shop page
  public List<Product> allProducts() {
    return PRODUCTS;
  }

  //findById: find a product by id, wrapped in Optional so "not found" is handled gracefully
  public Optional<Product> findById(String id) {
    return PRODUCTS.stream().filter(p -> p.id().equalsIgnoreCase(id)).findFirst();
  }
}
