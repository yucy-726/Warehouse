package com.coop.controller;

import com.coop.common.Result;
import com.coop.pojo.PurchaseOrder;
import com.coop.service.PurchaseOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 采购单管理
 * 权限：查询→全部；增改→MANAGER/OPERATOR；审核/完成/取消/删除→ADMIN/MANAGER
 */
@RestController
@RequestMapping("/purchase")
public class PurchaseOrderController {

    @Autowired
    private PurchaseOrderService purchaseOrderService;

    @GetMapping("/findById/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<PurchaseOrder> findById(@PathVariable Integer id) {
        return Result.success(purchaseOrderService.findById(id));
    }

    @GetMapping("/findAll")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<List<PurchaseOrder>> findAll() {
        return Result.success(purchaseOrderService.findAll());
    }

    @PostMapping("/insert")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR')")
    public Result<Void> insert(@Valid @RequestBody PurchaseOrder order) {
        purchaseOrderService.insert(order);
        return Result.success();
    }

    @PutMapping("/update")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR')")
    public Result<Void> update(@Valid @RequestBody PurchaseOrder order) {
        purchaseOrderService.update(order);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> delete(@PathVariable Integer id) {
        purchaseOrderService.delete(id);
        return Result.success();
    }

    @PutMapping("/approve/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> approve(@PathVariable Integer id) {
        purchaseOrderService.approve(id);
        return Result.success();
    }

    @PutMapping("/complete/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> complete(@PathVariable Integer id) {
        purchaseOrderService.complete(id);
        return Result.success();
    }

    @PutMapping("/cancel/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> cancel(@PathVariable Integer id) {
        purchaseOrderService.cancel(id);
        return Result.success();
    }
}
