package com.speakup.notification.controller;

import com.speakup.notification.listener.NotificationListener;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationListener notificationListener;

    public NotificationController(NotificationListener notificationListener) {
        this.notificationListener = notificationListener;
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello from Notification Service";
    }

    @GetMapping
    public List<Map<String, Object>> getAllNotifications() {
        return notificationListener.getNotifications();
    }
}
