package com.coop.service.impl;

import com.coop.common.BizException;
import com.coop.mapper.InventoryMapper;
import com.coop.pojo.Inventory;
import com.coop.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
public class InventoryServiceImpl implements InventoryService {

    @Autowired
    private InventoryMapper inventoryMapper;

    @Override
    public Inventory findById(Integer id) {
        Inventory inventory = inventoryMapper.findById(id);
        if (inventory == null) throw new BizException("库存记录不存在");
        return inventory;
    }

    @Override
    public List<Inventory> findAll() {
        return inventoryMapper.findAll();
    }

    @Override
    public void insert(Inventory inventory) {
        if (inventory.getQuantity() == null || inventory.getQuantity().compareTo(BigDecimal.ZERO) < 0) {
            throw new BizException("库存数量不能为负");
        }
        if (inventory.getStatus() == null || inventory.getStatus().trim().isEmpty()) {
            inventory.setStatus("正常");
        }
        inventoryMapper.insert(inventory);
    }

    @Override
    public void update(Inventory inventory) {
        if (inventory.getId() == null) throw new BizException("库存ID不能为空");
        findById(inventory.getId());
        if (inventory.getQuantity() == null || inventory.getQuantity().compareTo(BigDecimal.ZERO) < 0) {
            throw new BizException("库存数量不能为负");
        }
        inventoryMapper.update(inventory);
    }

    @Override
    public void delete(Integer id) {
        if (id == null) throw new BizException("库存ID不能为空");
        findById(id);
        inventoryMapper.delete(id);
    }

    @Override
    @Transactional
    public void stockIn(Integer productId, String batchNo, BigDecimal qty, String location, Date produceDate, Date expireDate) {
        Inventory existing = inventoryMapper.findByProductAndBatch(productId, batchNo);
        if (existing != null) {
            inventoryMapper.addQuantity(productId, batchNo, qty);
        } else {
            Inventory inv = new Inventory();
            inv.setProductId(productId);
            inv.setBatchNo(batchNo);
            inv.setQuantity(qty);
            inv.setLocation(location);
            inv.setStatus("正常");
            inv.setProduceDate(produceDate);
            inv.setExpireDate(expireDate);
            inventoryMapper.insert(inv);
        }
    }

    @Override
    @Transactional
    public void stockOut(Integer productId, String batchNo, BigDecimal qty) {
        Inventory existing = inventoryMapper.findByProductAndBatch(productId, batchNo);
        if (existing == null) {
            throw new BizException("库存不存在，无法出库");
        }
        BigDecimal remain = existing.getQuantity().subtract(qty);
        if (remain.compareTo(BigDecimal.ZERO) < 0) {
            throw new BizException("库存不足，当前库存：" + existing.getQuantity() + "，请求出库：" + qty);
        }
        inventoryMapper.subQuantity(productId, batchNo, qty);
        if (remain.compareTo(BigDecimal.ZERO) == 0) {
            existing.setQuantity(BigDecimal.ZERO);
            existing.setStatus("已出库");
            inventoryMapper.update(existing);
        }
    }
}
