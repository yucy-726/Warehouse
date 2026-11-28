package com.coop.service;

import com.coop.pojo.Inventory;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public interface InventoryService {
    Inventory findById(Integer id);
    List<Inventory> findAll();
    void insert(Inventory inventory);
    void update(Inventory inventory);
    void delete(Integer id);
    void stockIn(Integer productId, String batchNo, BigDecimal qty, String location, Date produceDate, Date expireDate);
    void stockOut(Integer productId, String batchNo, BigDecimal qty);
    List<Inventory> findLowStock();
    List<Inventory> findExpiringSoon(int days);
    List<Inventory> findExpired();
}
