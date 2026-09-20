package com.coop.service;

import com.coop.pojo.Product;

import java.util.List;

public interface ProductService {
    Product findById(Integer id);
    List<Product> findAll();
    void insert(Product product);
    void update(Product product);
    void delete(Integer id);
}
