package com.coop.controller;

import com.coop.common.Result;
import com.coop.pojo.OperationLog;
import com.coop.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 操作日志（审计追溯）
 * 权限：仅 ADMIN 和 AUDITOR 可查看
 */
@RestController
@RequestMapping("/log")
public class OperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    @GetMapping("/findAll")
    @PreAuthorize("hasAnyRole('ADMIN','AUDITOR')")
    public Result<List<OperationLog>> findAll() {
        return Result.success(operationLogService.findAll());
    }
}
