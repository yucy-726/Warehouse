package com.coop.controller;

import com.coop.common.Result;
import com.coop.pojo.SettlementRecord;
import com.coop.service.SettlementRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 结算记录管理
 */
@RestController
@RequestMapping("/settlement")
public class SettlementController {

    @Autowired
    private SettlementRecordService settlementRecordService;

    @GetMapping("/findById/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','AUDITOR')")
    public Result<SettlementRecord> findById(@PathVariable Integer id) {
        return Result.success(settlementRecordService.findById(id));
    }

    @GetMapping("/findAll")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','AUDITOR')")
    public Result<List<SettlementRecord>> findAll() {
        return Result.success(settlementRecordService.findAll());
    }

    @PostMapping("/insert")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> insert(@Valid @RequestBody SettlementRecord record) {
        settlementRecordService.insert(record);
        return Result.success();
    }

    @PutMapping("/update")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> update(@Valid @RequestBody SettlementRecord record) {
        settlementRecordService.update(record);
        return Result.success();
    }

    @DeleteMapping("/delete/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> delete(@PathVariable Integer id) {
        settlementRecordService.delete(id);
        return Result.success();
    }
}
