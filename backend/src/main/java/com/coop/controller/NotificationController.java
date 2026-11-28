package com.coop.controller;

import com.coop.common.Result;
import com.coop.pojo.Notification;
import com.coop.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统通知/预警
 */
@RestController
@RequestMapping("/notification")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/findAll")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<List<Notification>> findAll() {
        return Result.success(notificationService.findAll());
    }

    @GetMapping("/unreadCount")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<Integer> unreadCount() {
        return Result.success(notificationService.countUnread());
    }

    @PutMapping("/markRead/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<Void> markRead(@PathVariable Integer id) {
        notificationService.markRead(id);
        return Result.success();
    }

    @PutMapping("/markAllRead")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','OPERATOR','AUDITOR')")
    public Result<Void> markAllRead() {
        notificationService.markAllRead();
        return Result.success();
    }
}
