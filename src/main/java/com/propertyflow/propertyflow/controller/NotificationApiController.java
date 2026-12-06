package com.propertyflow.propertyflow.controller;

import com.propertyflow.propertyflow.dto.NotificationView;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.service.NotificationService;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

@Controller
public class NotificationApiController {

    private final NotificationService notificationService;

    public NotificationApiController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping(value = "/api/events/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(Model model) {
        User user = (User) model.getAttribute("currentUser");
        return notificationService.subscribe(user);
    }

    @GetMapping("/api/notifications")
    @ResponseBody
    public List<NotificationView> list(Model model) {
        User user = (User) model.getAttribute("currentUser");
        return notificationService.recent(user);
    }

    @GetMapping("/api/notifications/unread-count")
    @ResponseBody
    public Map<String, Long> unreadCount(Model model) {
        User user = (User) model.getAttribute("currentUser");
        return Map.of("unread", notificationService.unreadCount(user));
    }

    @PostMapping("/api/notifications/read")
    @ResponseBody
    public Map<String, Long> markAllRead(Model model) {
        User user = (User) model.getAttribute("currentUser");
        notificationService.markAllRead(user);
        return Map.of("unread", 0L);
    }
}