package com.coop.mapper;

import com.coop.pojo.WarehouseOrder;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface WarehouseOrderMapper {
    WarehouseOrder findById(Integer id);
    List<WarehouseOrder> findAll();
    void insert(WarehouseOrder order);
    void update(WarehouseOrder order);
    void delete(Integer id);
    int countByMember(@Param("memberId") Integer memberId);
    int countByCustomer(@Param("customerId") Integer customerId);
    int countByProduct(@Param("productId") Integer productId);
}
