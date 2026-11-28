package com.coop.mapper;

import com.coop.pojo.Notification;
import java.util.List;

public interface NotificationMapper {
    List<Notification> findAll();
    void insert(Notification notification);
    void markRead(Integer id);
    void markAllRead();
    int countUnread();
}
