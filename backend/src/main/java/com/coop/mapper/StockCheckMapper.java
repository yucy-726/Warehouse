package com.coop.mapper;

import com.coop.pojo.StockCheck;
import com.coop.pojo.StockCheckItem;
import java.util.List;

public interface StockCheckMapper {
    StockCheck findById(Integer id);
    List<StockCheck> findAll();
    void insert(StockCheck check);
    void update(StockCheck check);
    void delete(Integer id);
    void insertItem(StockCheckItem item);
    List<StockCheckItem> findItemsByCheckId(Integer checkId);
    void deleteItemsByCheckId(Integer checkId);
}
