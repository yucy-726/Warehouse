package com.coop.service;

import com.coop.pojo.Supplier;
import java.util.List;

public interface SupplierService {
    Supplier findById(Integer id);
    List<Supplier> findAll();
    void insert(Supplier supplier);
    void update(Supplier supplier);
    void delete(Integer id);
}
