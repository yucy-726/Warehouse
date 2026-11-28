package com.coop.service;

import com.coop.common.BizException;
import com.coop.mapper.WarehouseOrderMapper;
import com.coop.mq.StockEventPublisher;
import com.coop.pojo.WarehouseOrder;
import com.coop.service.impl.WarehouseOrderServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * WarehouseOrderService 单元测试 — 状态机流转
 */
@ExtendWith(MockitoExtension.class)
class WarehouseOrderServiceImplTest {

    @Mock
    private WarehouseOrderMapper warehouseOrderMapper;

    @Mock
    private InventoryService inventoryService;

    @Mock
    private StockEventPublisher stockEventPublisher;

    @InjectMocks
    private WarehouseOrderServiceImpl warehouseOrderService;

    private WarehouseOrder buildOrder(Integer id, String status, String type) {
        WarehouseOrder order = new WarehouseOrder();
        order.setId(id);
        order.setStatus(status);
        order.setType(type);
        order.setProductId(1);
        order.setQuantity(new BigDecimal("100"));
        return order;
    }

    @Test
    void approve_FromPending_ShouldSucceed() {
        WarehouseOrder order = buildOrder(1, "PENDING", "IN");
        when(warehouseOrderMapper.findById(1)).thenReturn(order);

        warehouseOrderService.approve(1);
        verify(warehouseOrderMapper).update(argThat(o -> "APPROVED".equals(o.getStatus())));
    }

    @Test
    void approve_FromApproved_ShouldFail() {
        WarehouseOrder order = buildOrder(1, "APPROVED", "IN");
        when(warehouseOrderMapper.findById(1)).thenReturn(order);

        assertThrows(BizException.class, () -> warehouseOrderService.approve(1));
    }

    @Test
    void complete_FromApproved_IN_ShouldCallStockIn() {
        WarehouseOrder order = buildOrder(1, "APPROVED", "IN");
        order.setBatchNo("RK-TEST-001");
        order.setLocation("A-01");
        when(warehouseOrderMapper.findById(1)).thenReturn(order);

        warehouseOrderService.complete(1);
        verify(inventoryService).stockIn(anyInt(), anyString(), any(BigDecimal.class), anyString(), any(), any());
        verify(warehouseOrderMapper).update(argThat(o -> "DONE".equals(o.getStatus())));
    }

    @Test
    void complete_FromApproved_OUT_ShouldCallStockOut() {
        WarehouseOrder order = buildOrder(1, "APPROVED", "OUT");
        order.setBatchNo("RK-TEST-001");
        when(warehouseOrderMapper.findById(1)).thenReturn(order);

        warehouseOrderService.complete(1);
        verify(inventoryService).stockOut(anyInt(), anyString(), any(BigDecimal.class));
        verify(warehouseOrderMapper).update(argThat(o -> "DONE".equals(o.getStatus())));
    }

    @Test
    void complete_FromPending_ShouldFail() {
        WarehouseOrder order = buildOrder(1, "PENDING", "IN");
        when(warehouseOrderMapper.findById(1)).thenReturn(order);

        assertThrows(BizException.class, () -> warehouseOrderService.complete(1));
    }

    @Test
    void cancel_FromPending_ShouldSucceed() {
        WarehouseOrder order = buildOrder(1, "PENDING", "IN");
        when(warehouseOrderMapper.findById(1)).thenReturn(order);

        warehouseOrderService.cancel(1);
        verify(warehouseOrderMapper).update(argThat(o -> "CANCELLED".equals(o.getStatus())));
    }

    @Test
    void cancel_FromDone_ShouldFail() {
        WarehouseOrder order = buildOrder(1, "DONE", "IN");
        when(warehouseOrderMapper.findById(1)).thenReturn(order);

        assertThrows(BizException.class, () -> warehouseOrderService.cancel(1));
    }

    @Test
    void delete_WhenApproved_ShouldFail() {
        WarehouseOrder order = buildOrder(1, "APPROVED", "IN");
        when(warehouseOrderMapper.findById(1)).thenReturn(order);

        assertThrows(BizException.class, () -> warehouseOrderService.delete(1));
    }

    @Test
    void delete_WhenDone_ShouldFail() {
        WarehouseOrder order = buildOrder(1, "DONE", "IN");
        when(warehouseOrderMapper.findById(1)).thenReturn(order);

        assertThrows(BizException.class, () -> warehouseOrderService.delete(1));
    }

    @Test
    void delete_WhenPending_ShouldSucceed() {
        WarehouseOrder order = buildOrder(1, "PENDING", "IN");
        when(warehouseOrderMapper.findById(1)).thenReturn(order);

        warehouseOrderService.delete(1);
        verify(warehouseOrderMapper).delete(1);
    }

    @Test
    void insert_WithTypeIN_ShouldGenerateRKOrderNo() {
        WarehouseOrder order = buildOrder(null, null, "IN");
        order.setMemberId(1);
        doAnswer(inv -> {
            WarehouseOrder o = inv.getArgument(0);
            o.setId(1);
            return null;
        }).when(warehouseOrderMapper).insert(any(WarehouseOrder.class));

        warehouseOrderService.insert(order);
        assertNotNull(order.getOrderNo());
        assertTrue(order.getOrderNo().startsWith("RK"));
    }

    @Test
    void insert_WithTypeOUT_WithoutBatch_ShouldFail() {
        WarehouseOrder order = buildOrder(null, null, "OUT");
        order.setCustomerId(1);
        order.setBatchNo(null);

        assertThrows(BizException.class, () -> warehouseOrderService.insert(order));
    }

    @Test
    void insert_WithTypeIN_WithoutMember_ShouldFail() {
        WarehouseOrder order = buildOrder(null, null, "IN");
        order.setMemberId(null);

        assertThrows(BizException.class, () -> warehouseOrderService.insert(order));
    }
}
