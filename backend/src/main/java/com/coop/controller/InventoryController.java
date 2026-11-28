package com.coop.controller;

import com.coop.common.Result;
import com.coop.pojo.Inventory;
import com.coop.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 库存管理
 * 权限：查询→仓库经理/仓储操作员/财务审计员；调整→仓库经理/仓储操作员；删除→仅仓库经理
 */
@RestController
@RequestMapping("/inventory")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @GetMapping("/findById/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<Inventory> findById(@PathVariable Integer id) {
        return Result.success(inventoryService.findById(id));
    }

    @GetMapping("/findAll")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<List<Inventory>> findAll() {
        return Result.success(inventoryService.findAll());
    }

    /** 低库存预警 */
    @GetMapping("/lowStock")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<List<Inventory>> lowStock() {
        return Result.success(inventoryService.findLowStock());
    }

    /** 临期预警（默认 7 天） */
    @GetMapping("/expiringSoon")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<List<Inventory>> expiringSoon(@RequestParam(defaultValue = "7") int days) {
        return Result.success(inventoryService.findExpiringSoon(days));
    }

    /** 已过期库存 */
    @GetMapping("/expired")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<List<Inventory>> expired() {
        return Result.success(inventoryService.findExpired());
    }

    @PostMapping("/insert")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR')")
    public Result<Void> insert(@Valid @RequestBody Inventory inventory) {
        inventoryService.insert(inventory);
        return Result.success();
    }

    @PutMapping("/update")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR')")
    public Result<Void> update(@Valid @RequestBody Inventory inventory) {
        inventoryService.update(inventory);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> delete(@PathVariable Integer id) {
        inventoryService.delete(id);
        return Result.success();
    }
}
