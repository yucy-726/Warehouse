package com.coop.controller;

import com.coop.common.Result;
import com.coop.pojo.WarehouseLocation;
import com.coop.service.WarehouseLocationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 库位管理
 */
@RestController
@RequestMapping("/location")
public class WarehouseLocationController {

    @Autowired
    private WarehouseLocationService locationService;

    @GetMapping("/findById/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<WarehouseLocation> findById(@PathVariable Integer id) {
        return Result.success(locationService.findById(id));
    }

    @GetMapping("/findAll")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<List<WarehouseLocation>> findAll() {
        return Result.success(locationService.findAll());
    }

    @PostMapping("/insert")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> insert(@Valid @RequestBody WarehouseLocation location) {
        locationService.insert(location);
        return Result.success();
    }

    @PutMapping("/update")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> update(@Valid @RequestBody WarehouseLocation location) {
        locationService.update(location);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> delete(@PathVariable Integer id) {
        locationService.delete(id);
        return Result.success();
    }
}
