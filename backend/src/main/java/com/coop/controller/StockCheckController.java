package com.coop.controller;

import com.coop.common.Result;
import com.coop.pojo.StockCheck;
import com.coop.service.StockCheckService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 库存盘点管理
 */
@RestController
@RequestMapping("/stockCheck")
public class StockCheckController {

    @Autowired
    private StockCheckService stockCheckService;

    @GetMapping("/findById/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<StockCheck> findById(@PathVariable Integer id) {
        return Result.success(stockCheckService.findById(id));
    }

    @GetMapping("/findAll")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<List<StockCheck>> findAll() {
        return Result.success(stockCheckService.findAll());
    }

    @PostMapping("/insert")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR')")
    public Result<Void> insert(@Valid @RequestBody StockCheck check) {
        stockCheckService.insert(check);
        return Result.success();
    }

    @PutMapping("/submit/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR')")
    public Result<Void> submit(@PathVariable Integer id) {
        stockCheckService.submit(id);
        return Result.success();
    }

    @PutMapping("/confirm/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> confirm(@PathVariable Integer id) {
        stockCheckService.confirm(id);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> delete(@PathVariable Integer id) {
        stockCheckService.delete(id);
        return Result.success();
    }
}
