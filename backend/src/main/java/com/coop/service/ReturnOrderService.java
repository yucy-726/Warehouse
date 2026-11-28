package com.coop.service;

import com.coop.pojo.ReturnOrder;
import java.util.List;

public interface ReturnOrderService {
    ReturnOrder findById(Integer id);
    List<ReturnOrder> findAll();
    void insert(ReturnOrder order);
    void approve(Integer id);
    void cancel(Integer id);
    void delete(Integer id);
}
