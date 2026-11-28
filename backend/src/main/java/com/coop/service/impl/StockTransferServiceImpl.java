package com.coop.service.impl;

import com.coop.common.BizException;
import com.coop.mapper.StockTransferMapper;
import com.coop.pojo.StockTransfer;
import com.coop.service.StockTransferService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class StockTransferServiceImpl implements StockTransferService {

    @Autowired
    private StockTransferMapper stockTransferMapper;

    @Override
    public StockTransfer findById(Integer id) {
        StockTransfer transfer = stockTransferMapper.findById(id);
        if (transfer == null) throw new BizException("调拨单不存在");
        return transfer;
    }

    @Override
    public List<StockTransfer> findAll() {
        return stockTransferMapper.findAll();
    }

    @Override
    @Transactional
    public void insert(StockTransfer transfer) {
        transfer.setTransferNo(generateTransferNo());
        if (transfer.getStatus() == null) transfer.setStatus("PENDING");
        stockTransferMapper.insert(transfer);
    }

    @Override
    @Transactional
    public void approve(Integer id) {
        StockTransfer transfer = findById(id);
        if (!"PENDING".equals(transfer.getStatus())) throw new BizException("只有待审核状态可以审核");
        transfer.setStatus("DONE");
        stockTransferMapper.update(transfer);
    }

    @Override
    @Transactional
    public void cancel(Integer id) {
        StockTransfer transfer = findById(id);
        if ("DONE".equals(transfer.getStatus())) throw new BizException("已完成的调拨单不可取消");
        transfer.setStatus("CANCELLED");
        stockTransferMapper.update(transfer);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        StockTransfer transfer = findById(id);
        if ("DONE".equals(transfer.getStatus())) throw new BizException("已完成的调拨单不可删除");
        stockTransferMapper.delete(id);
    }

    private String generateTransferNo() {
        String ts = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
        int rand = (int) (Math.random() * 9000) + 1000;
        return "DB" + ts + rand;
    }
}
