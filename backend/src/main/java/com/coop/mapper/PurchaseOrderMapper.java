package com.coop.mapper;

import com.coop.pojo.PurchaseOrder;
import java.util.List;

public interface PurchaseOrderMapper {
    PurchaseOrder findById(Integer id);
    List<PurchaseOrder> findAll();
    void insert(PurchaseOrder order);
    void update(PurchaseOrder order);
    void delete(Integer id);
    int countBySupplier(Integer supplierId);
    int countByProduct(Integer productId);
}
