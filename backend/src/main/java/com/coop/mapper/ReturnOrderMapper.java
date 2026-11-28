package com.coop.mapper;

import com.coop.pojo.ReturnOrder;
import java.util.List;

public interface ReturnOrderMapper {
    ReturnOrder findById(Integer id);
    List<ReturnOrder> findAll();
    void insert(ReturnOrder order);
    void update(ReturnOrder order);
    void delete(Integer id);
}
