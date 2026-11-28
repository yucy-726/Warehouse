package com.coop.service;

import com.coop.pojo.WarehouseLocation;
import java.util.List;

public interface WarehouseLocationService {
    WarehouseLocation findById(Integer id);
    List<WarehouseLocation> findAll();
    void insert(WarehouseLocation location);
    void update(WarehouseLocation location);
    void delete(Integer id);
}
