package com.coop.service;

import com.coop.pojo.ProductCategory;
import java.util.List;

public interface ProductCategoryService {
    ProductCategory findById(Integer id);
    List<ProductCategory> findAll();
    void insert(ProductCategory category);
    void update(ProductCategory category);
    void delete(Integer id);
}
