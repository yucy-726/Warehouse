package com.coop.mapper;

import com.coop.pojo.Inventory;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

public interface InventoryMapper {
    Inventory findById(Integer id);
    Inventory findByProductAndBatch(@Param("productId") Integer productId, @Param("batchNo") String batchNo);
    List<Inventory> findAll();
    void insert(Inventory inventory);
    void update(Inventory inventory);
    void delete(Integer id);
    void addQuantity(@Param("productId") Integer productId, @Param("batchNo") String batchNo, @Param("qty") BigDecimal qty);
    int subQuantity(@Param("productId") Integer productId, @Param("batchNo") String batchNo, @Param("qty") BigDecimal qty);
    int countByProduct(@Param("productId") Integer productId);
    List<Inventory> findLowStock();
    List<Inventory> findExpiringSoon(@Param("days") int days);
    List<Inventory> findExpired();
}
