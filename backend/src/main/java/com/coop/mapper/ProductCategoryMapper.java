package com.coop.mapper;

import com.coop.pojo.ProductCategory;
import java.util.List;

public interface ProductCategoryMapper {
    ProductCategory findById(Integer id);
    List<ProductCategory> findAll();
    void insert(ProductCategory category);
    void update(ProductCategory category);
    void delete(Integer id);
    int countByCategory(Integer id);
}
