package com.coop.controller;

import com.coop.common.Result;
import com.coop.pojo.Inventory;
import com.coop.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 库存管理
 */
@RestController
@RequestMapping("/inventory")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @GetMapping("/findById/{id}")
    public Result<Inventory> findById(@PathVariable Integer id) {
        return Result.success(inventoryService.findById(id));
    }

    @GetMapping("/findAll")
    public Result<List<Inventory>> findAll() {
        return Result.success(inventoryService.findAll());
    }

    @PostMapping("/insert")
    public Result<Void> insert(@Valid @RequestBody Inventory inventory) {
        inventoryService.insert(inventory);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<Void> update(@Valid @RequestBody Inventory inventory) {
        inventoryService.update(inventory);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        inventoryService.delete(id);
        return Result.success();
    }
}
