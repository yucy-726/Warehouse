package com.coop.service;

import com.coop.pojo.PurchaseOrder;
import java.util.List;

public interface PurchaseOrderService {
    PurchaseOrder findById(Integer id);
    List<PurchaseOrder> findAll();
    void insert(PurchaseOrder order);
    void update(PurchaseOrder order);
    void delete(Integer id);
    void approve(Integer id);
    void complete(Integer id);
    void cancel(Integer id);
}
