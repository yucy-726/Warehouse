package com.coop.service;

import com.coop.common.BizException;
import com.coop.mapper.InventoryMapper;
import com.coop.pojo.Inventory;
import com.coop.service.CacheService;
import com.coop.service.impl.InventoryServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * InventoryService 单元测试 — 入库/出库/并发安全
 */
@ExtendWith(MockitoExtension.class)
class InventoryServiceImplTest {

    @Mock
    private InventoryMapper inventoryMapper;

    @Mock
    private CacheService cacheService;

    @InjectMocks
    private InventoryServiceImpl inventoryService;

    @Test
    void stockIn_NewBatch_ShouldInsert() {
        when(inventoryMapper.findByProductAndBatch(1, "RK-TEST-001")).thenReturn(null);

        inventoryService.stockIn(1, "RK-TEST-001", new BigDecimal("100"), "A-01", new Date(), new Date());
        verify(inventoryMapper).insert(any(Inventory.class));
    }

    @Test
    void stockIn_ExistingBatch_ShouldAddQuantity() {
        Inventory existing = new Inventory();
        existing.setId(1);
        existing.setQuantity(new BigDecimal("50"));
        when(inventoryMapper.findByProductAndBatch(1, "RK-TEST-001")).thenReturn(existing);

        inventoryService.stockIn(1, "RK-TEST-001", new BigDecimal("30"), "A-01", new Date(), new Date());
        verify(inventoryMapper).addQuantity(1, "RK-TEST-001", new BigDecimal("30"));
    }

    @Test
    void stockOut_WithSufficientStock_ShouldSubtract() {
        Inventory existing = new Inventory();
        existing.setId(1);
        existing.setQuantity(new BigDecimal("100"));
        when(inventoryMapper.findByProductAndBatch(1, "RK-TEST-001")).thenReturn(existing);
        when(inventoryMapper.subQuantity(1, "RK-TEST-001", new BigDecimal("30"))).thenReturn(1);

        // 扣减后再次查询（用于判断是否归零）
        Inventory updated = new Inventory();
        updated.setId(1);
        updated.setQuantity(new BigDecimal("70"));
        when(inventoryMapper.findByProductAndBatch(1, "RK-TEST-001")).thenReturn(existing, updated);

        inventoryService.stockOut(1, "RK-TEST-001", new BigDecimal("30"));
        verify(inventoryMapper).subQuantity(1, "RK-TEST-001", new BigDecimal("30"));
    }

    @Test
    void stockOut_WithInsufficientStock_ShouldThrowException() {
        Inventory existing = new Inventory();
        existing.setId(1);
        existing.setQuantity(new BigDecimal("10"));
        when(inventoryMapper.findByProductAndBatch(1, "RK-TEST-001")).thenReturn(existing);
        // SQL 守卫返回 0 行（并发扣减失败）
        when(inventoryMapper.subQuantity(1, "RK-TEST-001", new BigDecimal("50"))).thenReturn(0);

        assertThrows(BizException.class, () -> inventoryService.stockOut(1, "RK-TEST-001", new BigDecimal("50")));
    }

    @Test
    void stockOut_WithNonExistentBatch_ShouldThrowException() {
        when(inventoryMapper.findByProductAndBatch(1, "NOT-EXIST")).thenReturn(null);

        assertThrows(BizException.class, () -> inventoryService.stockOut(1, "NOT-EXIST", new BigDecimal("10")));
    }

    @Test
    void stockOut_WhenStockReachesZero_ShouldMarkAsOut() {
        Inventory existing = new Inventory();
        existing.setId(1);
        existing.setQuantity(new BigDecimal("30"));
        when(inventoryMapper.findByProductAndBatch(1, "RK-TEST-001")).thenReturn(existing);
        when(inventoryMapper.subQuantity(1, "RK-TEST-001", new BigDecimal("30"))).thenReturn(1);

        // 扣减后数量归零
        Inventory updated = new Inventory();
        updated.setId(1);
        updated.setQuantity(BigDecimal.ZERO);
        when(inventoryMapper.findByProductAndBatch(1, "RK-TEST-001")).thenReturn(existing, updated);

        inventoryService.stockOut(1, "RK-TEST-001", new BigDecimal("30"));
        verify(inventoryMapper).update(argThat(inv -> "已出库".equals(inv.getStatus())));
    }
}
