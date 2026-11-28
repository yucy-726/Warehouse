package com.coop.controller;

import com.coop.common.Result;
import com.coop.pojo.ReturnOrder;
import com.coop.service.ReturnOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 退货单管理
 */
@RestController
@RequestMapping("/returnOrder")
public class ReturnOrderController {

    @Autowired
    private ReturnOrderService returnOrderService;

    @GetMapping("/findById/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<ReturnOrder> findById(@PathVariable Integer id) {
        return Result.success(returnOrderService.findById(id));
    }

    @GetMapping("/findAll")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<List<ReturnOrder>> findAll() {
        return Result.success(returnOrderService.findAll());
    }

    @PostMapping("/insert")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR')")
    public Result<Void> insert(@Valid @RequestBody ReturnOrder order) {
        returnOrderService.insert(order);
        return Result.success();
    }

    @PutMapping("/approve/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> approve(@PathVariable Integer id) {
        returnOrderService.approve(id);
        return Result.success();
    }

    @PutMapping("/cancel/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> cancel(@PathVariable Integer id) {
        returnOrderService.cancel(id);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> delete(@PathVariable Integer id) {
        returnOrderService.delete(id);
        return Result.success();
    }
}
