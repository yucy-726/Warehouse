package com.coop.service.impl;

import com.coop.common.BizException;
import com.coop.mapper.InventoryMapper;
import com.coop.pojo.Inventory;
import com.coop.service.CacheService;
import com.coop.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 库存服务：列表/低库存查询走 Redis 短缓存，写操作主动失效（Cache Aside）
 * - 库存数据变动频繁，缓存 TTL 设为 60 秒短过期 + 写后立即删除双保险
 */
@Service
public class InventoryServiceImpl implements InventoryService {

    /** 库存列表缓存 key */
    private static final String LIST_KEY = "coop:inventory:list";
    /** 低库存预警列表缓存 key */
    private static final String LOW_STOCK_KEY = "coop:inventory:low";
    /** 列表缓存 60 秒（数据变动频繁，短 TTL） */
    private static final long LIST_TTL = 60L;

    @Autowired
    private InventoryMapper inventoryMapper;

    @Autowired
    private CacheService cacheService;

    @Override
    public Inventory findById(Integer id) {
        Inventory inventory = inventoryMapper.findById(id);
        if (inventory == null) throw new BizException("库存记录不存在");
        return inventory;
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Inventory> findAll() {
        Object cached = cacheService.get(LIST_KEY);
        if (cached instanceof List) {
            return (List<Inventory>) cached;
        }
        List<Inventory> list = inventoryMapper.findAll();
        cacheService.set(LIST_KEY, list, LIST_TTL);
        return list;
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
        evictCache();
    }

    @Override
    public void update(Inventory inventory) {
        if (inventory.getId() == null) throw new BizException("库存ID不能为空");
        findById(inventory.getId());
        if (inventory.getQuantity() == null || inventory.getQuantity().compareTo(BigDecimal.ZERO) < 0) {
            throw new BizException("库存数量不能为负");
        }
        inventoryMapper.update(inventory);
        evictCache();
    }

    @Override
    public void delete(Integer id) {
        if (id == null) throw new BizException("库存ID不能为空");
        findById(id);
        inventoryMapper.delete(id);
        evictCache();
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
        evictCache();
    }

    @Override
    @Transactional
    public void stockOut(Integer productId, String batchNo, BigDecimal qty) {
        Inventory existing = inventoryMapper.findByProductAndBatch(productId, batchNo);
        if (existing == null) {
            throw new BizException("库存不存在，无法出库");
        }
        int rows = inventoryMapper.subQuantity(productId, batchNo, qty);
        if (rows == 0) {
            throw new BizException("库存不足，当前库存：" + existing.getQuantity() + "，请求出库：" + qty);
        }
        // 重新查询最新数量，判断是否归零
        Inventory updated = inventoryMapper.findByProductAndBatch(productId, batchNo);
        if (updated != null && updated.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            updated.setQuantity(BigDecimal.ZERO);
            updated.setStatus("已出库");
            inventoryMapper.update(updated);
        }
        evictCache();
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Inventory> findLowStock() {
        Object cached = cacheService.get(LOW_STOCK_KEY);
        if (cached instanceof List) {
            return (List<Inventory>) cached;
        }
        List<Inventory> list = inventoryMapper.findLowStock();
        cacheService.set(LOW_STOCK_KEY, list, LIST_TTL);
        return list;
    }

    @Override
    public List<Inventory> findExpiringSoon(int days) {
        return inventoryMapper.findExpiringSoon(days);
    }

    @Override
    public List<Inventory> findExpired() {
        return inventoryMapper.findExpired();
    }

    /**
     * 写操作后主动失效库存相关缓存（先更新库、再删缓存）
     */
    private void evictCache() {
        cacheService.delete(LIST_KEY, LOW_STOCK_KEY);
    }
}
