package com.coop.service;

import com.coop.pojo.WarehouseOrder;

import java.util.List;

public interface WarehouseOrderService {
    WarehouseOrder findById(Integer id);
    List<WarehouseOrder> findAll();
    void insert(WarehouseOrder order);
    void update(WarehouseOrder order);
    void delete(Integer id);
    void approve(Integer id);
    void complete(Integer id);
    void cancel(Integer id);
}
