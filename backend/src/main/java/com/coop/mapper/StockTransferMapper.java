package com.coop.mapper;

import com.coop.pojo.StockTransfer;
import java.util.List;

public interface StockTransferMapper {
    StockTransfer findById(Integer id);
    List<StockTransfer> findAll();
    void insert(StockTransfer transfer);
    void update(StockTransfer transfer);
    void delete(Integer id);
}
