package com.coop.controller;

import com.coop.common.Result;
import com.coop.pojo.WarehouseOrder;
import com.coop.service.WarehouseOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 出入库单据
 */
@RestController
@RequestMapping("/order")
public class WarehouseOrderController {

    @Autowired
    private WarehouseOrderService warehouseOrderService;

    @GetMapping("/findById/{id}")
    public Result<WarehouseOrder> findById(@PathVariable Integer id) {
        return Result.success(warehouseOrderService.findById(id));
    }

    @GetMapping("/findAll")
    public Result<List<WarehouseOrder>> findAll() {
        return Result.success(warehouseOrderService.findAll());
    }

    @PostMapping("/insert")
    public Result<Void> insert(@Valid @RequestBody WarehouseOrder order) {
        warehouseOrderService.insert(order);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<Void> update(@Valid @RequestBody WarehouseOrder order) {
        warehouseOrderService.update(order);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        warehouseOrderService.delete(id);
        return Result.success();
    }

    @PutMapping("/approve/{id}")
    public Result<Void> approve(@PathVariable Integer id) {
        warehouseOrderService.approve(id);
        return Result.success();
    }

    @PutMapping("/complete/{id}")
    public Result<Void> complete(@PathVariable Integer id) {
        warehouseOrderService.complete(id);
        return Result.success();
    }

    @PutMapping("/cancel/{id}")
    public Result<Void> cancel(@PathVariable Integer id) {
        warehouseOrderService.cancel(id);
        return Result.success();
    }
}
