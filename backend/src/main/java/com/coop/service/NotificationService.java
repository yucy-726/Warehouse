package com.coop.service;

import com.coop.pojo.Notification;
import java.util.List;

public interface NotificationService {
    List<Notification> findAll();
    void insert(Notification notification);
    void markRead(Integer id);
    void markAllRead();
    int countUnread();
}
