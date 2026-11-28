package com.coop.service.impl;

import com.coop.common.BizException;
import com.coop.mapper.StockCheckMapper;
import com.coop.pojo.StockCheck;
import com.coop.pojo.StockCheckItem;
import com.coop.service.StockCheckService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class StockCheckServiceImpl implements StockCheckService {

    @Autowired
    private StockCheckMapper stockCheckMapper;

    @Override
    public StockCheck findById(Integer id) {
        StockCheck check = stockCheckMapper.findById(id);
        if (check == null) throw new BizException("盘点单不存在");
        check.setItems(stockCheckMapper.findItemsByCheckId(id));
        return check;
    }

    @Override
    public List<StockCheck> findAll() {
        return stockCheckMapper.findAll();
    }

    @Override
    @Transactional
    public void insert(StockCheck check) {
        check.setCheckNo(generateCheckNo());
        if (check.getStatus() == null) check.setStatus("DRAFT");
        check.setTotalDiff(BigDecimal.ZERO);
        stockCheckMapper.insert(check);

        if (check.getItems() != null) {
            BigDecimal totalDiff = BigDecimal.ZERO;
            for (StockCheckItem item : check.getItems()) {
                item.setCheckId(check.getId());
                item.setDiffQty(item.getActualQty().subtract(item.getBookQty()));
                stockCheckMapper.insertItem(item);
                totalDiff = totalDiff.add(item.getDiffQty());
            }
            check.setTotalDiff(totalDiff);
            stockCheckMapper.update(check);
        }
    }

    @Override
    @Transactional
    public void submit(Integer id) {
        StockCheck check = findById(id);
        if (!"DRAFT".equals(check.getStatus())) throw new BizException("只有草稿状态可以提交");
        check.setStatus("SUBMITTED");
        stockCheckMapper.update(check);
    }

    @Override
    @Transactional
    public void confirm(Integer id) {
        StockCheck check = findById(id);
        if (!"SUBMITTED".equals(check.getStatus())) throw new BizException("只有已提交状态可以确认");
        check.setStatus("CONFIRMED");
        stockCheckMapper.update(check);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        StockCheck check = findById(id);
        if ("CONFIRMED".equals(check.getStatus())) throw new BizException("已确认的盘点单不可删除");
        stockCheckMapper.deleteItemsByCheckId(id);
        stockCheckMapper.delete(id);
    }

    private String generateCheckNo() {
        String ts = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
        int rand = (int) (Math.random() * 9000) + 1000;
        return "PD" + ts + rand;
    }
}
