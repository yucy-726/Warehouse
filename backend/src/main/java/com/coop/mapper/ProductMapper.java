package com.coop.mapper;

import com.coop.pojo.Product;

import java.util.List;

public interface ProductMapper {
    Product findById(Integer id);
    List<Product> findAll();
    void insert(Product product);
    void update(Product product);
    void delete(Integer id);
}
