package com.coop.mapper;

import com.coop.pojo.Supplier;
import java.util.List;

public interface SupplierMapper {
    Supplier findById(Integer id);
    List<Supplier> findAll();
    void insert(Supplier supplier);
    void update(Supplier supplier);
    void delete(Integer id);
    int countBySupplier(Integer id);
}
