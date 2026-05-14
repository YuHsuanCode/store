package com.yuhsuan.store.domain;

import java.math.BigDecimal;
/*
Product is a product in the catalog.
Record is a immutable class that contains the data.
It contains an id, name, description, price and image url.
*/
public record Product(
    String id, String name, String description, BigDecimal priceUsd, String imageUrl) {}
