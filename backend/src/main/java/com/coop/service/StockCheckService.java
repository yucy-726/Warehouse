package com.coop.service;

import com.coop.pojo.StockCheck;
import java.util.List;

public interface StockCheckService {
    StockCheck findById(Integer id);
    List<StockCheck> findAll();
    void insert(StockCheck check);
    void submit(Integer id);
    void confirm(Integer id);
    void delete(Integer id);
}
