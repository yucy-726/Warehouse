package com.coop.service.impl;

import com.coop.common.BizException;
import com.coop.mapper.PurchaseOrderMapper;
import com.coop.pojo.PurchaseOrder;
import com.coop.service.PurchaseOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    @Autowired
    private PurchaseOrderMapper purchaseOrderMapper;

    @Override
    public PurchaseOrder findById(Integer id) {
        PurchaseOrder order = purchaseOrderMapper.findById(id);
        if (order == null) throw new BizException("采购单不存在");
        return order;
    }

    @Override
    public List<PurchaseOrder> findAll() {
        return purchaseOrderMapper.findAll();
    }

    @Override
    @Transactional
    public void insert(PurchaseOrder order) {
        order.setOrderNo(generateOrderNo());
        if (order.getTotalAmount() == null && order.getUnitPrice() != null && order.getQuantity() != null) {
            order.setTotalAmount(order.getUnitPrice().multiply(order.getQuantity()));
        }
        if (order.getStatus() == null) order.setStatus("PENDING");
        purchaseOrderMapper.insert(order);
    }

    @Override
    @Transactional
    public void update(PurchaseOrder order) {
        if (order.getId() == null) throw new BizException("采购单ID不能为空");
        findById(order.getId());
        if ("DONE".equals(order.getStatus())) throw new BizException("已完成的采购单不可修改");
        purchaseOrderMapper.update(order);
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        PurchaseOrder order = findById(id);
        if ("DONE".equals(order.getStatus())) throw new BizException("已完成的采购单不可删除");
        if ("APPROVED".equals(order.getStatus())) throw new BizException("已审核的采购单不可删除，请先取消");
        purchaseOrderMapper.delete(id);
    }

    @Override
    @Transactional
    public void approve(Integer id) {
        PurchaseOrder order = findById(id);
        if (!"PENDING".equals(order.getStatus())) throw new BizException("只有待审核状态可以审核");
        order.setStatus("APPROVED");
        purchaseOrderMapper.update(order);
    }

    @Override
    @Transactional
    public void complete(Integer id) {
        PurchaseOrder order = findById(id);
        if (!"APPROVED".equals(order.getStatus())) throw new BizException("只有已审核状态可以完成");
        order.setStatus("DONE");
        order.setActualDate(new Date());
        purchaseOrderMapper.update(order);
    }

    @Override
    @Transactional
    public void cancel(Integer id) {
        PurchaseOrder order = findById(id);
        if ("DONE".equals(order.getStatus())) throw new BizException("已完成的采购单不可取消");
        order.setStatus("CANCELLED");
        purchaseOrderMapper.update(order);
    }

    private String generateOrderNo() {
        String ts = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
        int rand = (int) (Math.random() * 9000) + 1000;
        return "CG" + ts + rand;
    }
}
