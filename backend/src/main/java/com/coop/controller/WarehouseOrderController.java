package com.coop.controller;

import com.coop.common.Result;
import com.coop.pojo.WarehouseOrder;
import com.coop.service.WarehouseOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 出入库单据
 * 权限：查询→全部角色；创建/修改→仓库经理/仓储操作员；审核/完成/取消/删除→仅仓库经理
 */
@RestController
@RequestMapping("/order")
public class WarehouseOrderController {

    @Autowired
    private WarehouseOrderService warehouseOrderService;

    @GetMapping("/findById/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<WarehouseOrder> findById(@PathVariable Integer id) {
        return Result.success(warehouseOrderService.findById(id));
    }

    @GetMapping("/findAll")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<List<WarehouseOrder>> findAll() {
        return Result.success(warehouseOrderService.findAll());
    }

    @PostMapping("/insert")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR')")
    public Result<Void> insert(@Valid @RequestBody WarehouseOrder order) {
        warehouseOrderService.insert(order);
        return Result.success();
    }

    @PutMapping("/update")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR')")
    public Result<Void> update(@Valid @RequestBody WarehouseOrder order) {
        warehouseOrderService.update(order);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> delete(@PathVariable Integer id) {
        warehouseOrderService.delete(id);
        return Result.success();
    }

    @PutMapping("/approve/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> approve(@PathVariable Integer id) {
        warehouseOrderService.approve(id);
        return Result.success();
    }

    @PutMapping("/complete/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> complete(@PathVariable Integer id) {
        warehouseOrderService.complete(id);
        return Result.success();
    }

    @PutMapping("/cancel/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> cancel(@PathVariable Integer id) {
        warehouseOrderService.cancel(id);
        return Result.success();
    }
}
