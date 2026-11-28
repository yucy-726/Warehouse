package com.coop.controller;

import com.coop.common.Result;
import com.coop.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 统计接口 — 仪表盘数据
 */
@RestController
@RequestMapping("/stats")
public class StatsController {

    @Autowired
    private MemberMapper memberMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private CustomerMapper customerMapper;
    @Autowired
    private InventoryMapper inventoryMapper;
    @Autowired
    private WarehouseOrderMapper warehouseOrderMapper;
    @Autowired
    private NotificationMapper notificationMapper;

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<Map<String, Object>> dashboard() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("memberCount", memberMapper.findAll().size());
        stats.put("productCount", productMapper.findAll().size());
        stats.put("customerCount", customerMapper.findAll().size());
        stats.put("inventoryCount", inventoryMapper.findAll().size());
        stats.put("orderCount", warehouseOrderMapper.findAll().size());
        stats.put("lowStockCount", inventoryMapper.findLowStock().size());
        stats.put("expiringSoonCount", inventoryMapper.findExpiringSoon(7).size());
        stats.put("expiredCount", inventoryMapper.findExpired().size());
        stats.put("unreadNotification", notificationMapper.countUnread());
        return Result.success(stats);
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','AUDITOR')")
    public Result<Map<String, Object>> summary() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalMembers", memberMapper.findAll().size());
        stats.put("totalProducts", productMapper.findAll().size());
        stats.put("totalCustomers", customerMapper.findAll().size());
        stats.put("totalInventory", inventoryMapper.findAll().size());
        stats.put("totalOrders", warehouseOrderMapper.findAll().size());
        return Result.success(stats);
    }
}
