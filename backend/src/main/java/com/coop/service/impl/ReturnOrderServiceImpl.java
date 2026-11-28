package com.coop.service.impl;

import com.coop.common.BizException;
import com.coop.mapper.ReturnOrderMapper;
import com.coop.pojo.ReturnOrder;
import com.coop.service.ReturnOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class ReturnOrderServiceImpl implements ReturnOrderService {

    @Autowired
    private ReturnOrderMapper returnOrderMapper;

    @Override
    public ReturnOrder findById(Integer id) {
        ReturnOrder order = returnOrderMapper.findById(id);
        if (order == null) throw new BizException("退货单不存在");
        return order;
    }

    @Override
    public List<ReturnOrder> findAll() {
        return returnOrderMapper.findAll();
    }

    @Override
    @Transactional
    public void insert(ReturnOrder order) {
        order.setReturnNo(generateReturnNo());
        if (order.getStatus() == null) order.setStatus("PENDING");
        returnOrderMapper.insert(order);
    }

    @Override
    @Transactional
    public void approve(Integer id) {
        ReturnOrder order = findById(id);
        if (!"PENDING".equals(order.getStatus())) throw new BizException("只有待审核状态可以审核");
        order.setStatus("DONE");
        returnOrderMapper.update(order);
    }

    @Override
    @Transactional
    public void cancel(Integer id) {
        ReturnOrder order = findById(id);
        if ("DONE".equals(order.getStatus())) throw new BizException("已完成的退货单不可取消");
        order.setStatus("CANCELLED");
        returnOrderMapper.update(order);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        ReturnOrder order = findById(id);
        if ("DONE".equals(order.getStatus())) throw new BizException("已完成的退货单不可删除");
        returnOrderMapper.delete(id);
    }

    private String generateReturnNo() {
        String ts = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
        int rand = (int) (Math.random() * 9000) + 1000;
        return "TH" + ts + rand;
    }
}
