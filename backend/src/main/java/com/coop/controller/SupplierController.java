package com.coop.controller;

import com.coop.common.Result;
import com.coop.pojo.Supplier;
import com.coop.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 供应商管理
 * 权限：查询→全部角色；增改→仓库经理/仓储操作员；删除→仅仓库经理
 */
@RestController
@RequestMapping("/supplier")
public class SupplierController {

    @Autowired
    private SupplierService supplierService;

    @GetMapping("/findById/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<Supplier> findById(@PathVariable Integer id) {
        return Result.success(supplierService.findById(id));
    }

    @GetMapping("/findAll")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<List<Supplier>> findAll() {
        return Result.success(supplierService.findAll());
    }

    @PostMapping("/insert")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR')")
    public Result<Void> insert(@Valid @RequestBody Supplier supplier) {
        supplierService.insert(supplier);
        return Result.success();
    }

    @PutMapping("/update")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR')")
    public Result<Void> update(@Valid @RequestBody Supplier supplier) {
        supplierService.update(supplier);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> delete(@PathVariable Integer id) {
        supplierService.delete(id);
        return Result.success();
    }
}
