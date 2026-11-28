package com.coop.service.impl;

import com.coop.common.BizException;
import com.coop.mapper.WarehouseOrderMapper;
import com.coop.mq.StockEvent;
import com.coop.mq.StockEventPublisher;
import com.coop.pojo.WarehouseOrder;
import com.coop.service.InventoryService;
import com.coop.service.WarehouseOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class WarehouseOrderServiceImpl implements WarehouseOrderService {

    @Autowired
    private WarehouseOrderMapper warehouseOrderMapper;

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private StockEventPublisher stockEventPublisher;

    @Override
    public WarehouseOrder findById(Integer id) {
        WarehouseOrder order = warehouseOrderMapper.findById(id);
        if (order == null) throw new BizException("单据不存在");
        return order;
    }

    @Override
    public List<WarehouseOrder> findAll() {
        return warehouseOrderMapper.findAll();
    }

    @Override
    @Transactional
    public void insert(WarehouseOrder order) {
        order.setOrderNo(generateOrderNo(order.getType()));
        if ("IN".equals(order.getType())) {
            // 入库单批次号可自动生成
            if (order.getBatchNo() == null || order.getBatchNo().isEmpty()) {
                order.setBatchNo(generateBatchNo());
            }
        } else if ("OUT".equals(order.getType())) {
            // 出库单必须指定一个库存中已存在的批次号
            if (order.getBatchNo() == null || order.getBatchNo().trim().isEmpty()) {
                throw new BizException("出库单必须选择库存批次号");
            }
        } else {
            throw new BizException("未知的单据类型: " + order.getType());
        }
        if ("IN".equals(order.getType()) && order.getMemberId() == null) {
            throw new BizException("入库单必须选择交售成员");
        }
        if ("OUT".equals(order.getType()) && order.getCustomerId() == null) {
            throw new BizException("出库单必须选择客户");
        }
        if (order.getTotalAmount() == null && order.getUnitPrice() != null && order.getQuantity() != null) {
            order.setTotalAmount(order.getUnitPrice().multiply(order.getQuantity()));
        }
        if (order.getStatus() == null) {
            order.setStatus("PENDING");
        }
        warehouseOrderMapper.insert(order);
    }

    @Override
    public void update(WarehouseOrder order) {
        if (order.getId() == null) throw new BizException("单据ID不能为空");
        findById(order.getId());
        if ("DONE".equals(order.getStatus())) {
            throw new BizException("已完成单据不可修改");
        }
        warehouseOrderMapper.update(order);
    }

    @Override
    public void delete(Integer id) {
        if (id == null) throw new BizException("单据ID不能为空");
        WarehouseOrder order = findById(id);
        if ("DONE".equals(order.getStatus())) {
            throw new BizException("已完成单据不可删除，如需撤销请先处理库存");
        }
        if ("APPROVED".equals(order.getStatus())) {
            throw new BizException("已审核单据不可删除，请先取消");
        }
        warehouseOrderMapper.delete(id);
    }

    @Override
    @Transactional
    public void approve(Integer id) {
        WarehouseOrder order = warehouseOrderMapper.findById(id);
        if (order == null) throw new BizException("单据不存在");
        if (!"PENDING".equals(order.getStatus())) throw new BizException("只有待审核状态可以审核");
        order.setStatus("APPROVED");
        warehouseOrderMapper.update(order);
    }

    @Override
    @Transactional
    public void complete(Integer id) {
        WarehouseOrder order = warehouseOrderMapper.findById(id);
        if (order == null) throw new BizException("单据不存在");
        if (!"APPROVED".equals(order.getStatus())) throw new BizException("只有已审核状态可以执行完成操作");

        if ("IN".equals(order.getType())) {
            inventoryService.stockIn(
                order.getProductId(), order.getBatchNo(), order.getQuantity(),
                order.getLocation(), order.getProduceDate(), order.getExpireDate()
            );
        } else if ("OUT".equals(order.getType())) {
            inventoryService.stockOut(order.getProductId(), order.getBatchNo(), order.getQuantity());
        } else {
            throw new BizException("未知的单据类型: " + order.getType());
        }

        order.setStatus("DONE");
        warehouseOrderMapper.update(order);
        // 库存变更完成，事务提交后投递 MQ 事件（异步做低库存预警检查）
        publishStockEventAfterCommit(order);
    }

    @Override
    @Transactional
    public void cancel(Integer id) {
        WarehouseOrder order = warehouseOrderMapper.findById(id);
        if (order == null) throw new BizException("单据不存在");
        if ("DONE".equals(order.getStatus())) throw new BizException("单据已完成，不可取消");
        order.setStatus("CANCELLED");
        warehouseOrderMapper.update(order);
    }

    /**
     * 事务提交后再发 MQ 消息：避免事务回滚但消息已发出去的不一致问题。
     * 无事务上下文时（如单元测试）直接发送。
     */
    private void publishStockEventAfterCommit(WarehouseOrder order) {
        StockEvent event = new StockEvent();
        event.setOrderId(order.getId());
        event.setOrderNo(order.getOrderNo());
        event.setType(order.getType());
        event.setProductId(order.getProductId());
        event.setBatchNo(order.getBatchNo());
        event.setQuantity(order.getQuantity());
        event.setEventTime(new Date());

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    stockEventPublisher.publish(event);
                }
            });
        } else {
            stockEventPublisher.publish(event);
        }
    }

    private String generateOrderNo(String type) {
        String prefix = "IN".equals(type) ? "RK" : "CK";
        // 精确到毫秒并追加随机数，避免同一秒内批量建单时单据号重复
        String ts = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
        int rand = (int) (Math.random() * 9000) + 1000;
        return prefix + ts + rand;
    }

    private String generateBatchNo() {
        String date = new SimpleDateFormat("yyyyMMdd").format(new Date());
        int rand = (int)(Math.random() * 9000) + 1000;
        return "B" + date + rand;
    }
}
