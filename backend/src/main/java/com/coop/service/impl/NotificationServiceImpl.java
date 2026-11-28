package com.coop.service.impl;

import com.coop.mapper.NotificationMapper;
import com.coop.pojo.Notification;
import com.coop.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    public List<Notification> findAll() {
        return notificationMapper.findAll();
    }

    @Override
    @Transactional
    public void insert(Notification notification) {
        notificationMapper.insert(notification);
    }

    @Override
    @Transactional
    public void markRead(Integer id) {
        notificationMapper.markRead(id);
    }

    @Override
    @Transactional
    public void markAllRead() {
        notificationMapper.markAllRead();
    }

    @Override
    public int countUnread() {
        return notificationMapper.countUnread();
    }
}
