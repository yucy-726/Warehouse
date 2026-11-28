package com.coop.service;

import com.coop.pojo.StockTransfer;
import java.util.List;

public interface StockTransferService {
    StockTransfer findById(Integer id);
    List<StockTransfer> findAll();
    void insert(StockTransfer transfer);
    void approve(Integer id);
    void cancel(Integer id);
    void delete(Integer id);
}
