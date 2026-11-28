package com.coop.controller;

import com.coop.common.Result;
import com.coop.pojo.StockTransfer;
import com.coop.service.StockTransferService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 库存调拨管理
 */
@RestController
@RequestMapping("/stockTransfer")
public class StockTransferController {

    @Autowired
    private StockTransferService stockTransferService;

    @GetMapping("/findById/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<StockTransfer> findById(@PathVariable Integer id) {
        return Result.success(stockTransferService.findById(id));
    }

    @GetMapping("/findAll")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<List<StockTransfer>> findAll() {
        return Result.success(stockTransferService.findAll());
    }

    @PostMapping("/insert")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR')")
    public Result<Void> insert(@Valid @RequestBody StockTransfer transfer) {
        stockTransferService.insert(transfer);
        return Result.success();
    }

    @PutMapping("/approve/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> approve(@PathVariable Integer id) {
        stockTransferService.approve(id);
        return Result.success();
    }

    @PutMapping("/cancel/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> cancel(@PathVariable Integer id) {
        stockTransferService.cancel(id);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> delete(@PathVariable Integer id) {
        stockTransferService.delete(id);
        return Result.success();
    }
}
