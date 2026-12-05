package com.propertyflow.propertyflow.dto;

import com.propertyflow.propertyflow.model.Notification;

import java.time.format.DateTimeFormatter;

public record NotificationView(
        Long id,
        String type,
        String typeLabel,
        String message,
        String link,
        boolean read,
        String createdAt) {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd MMM, HH:mm");

    public static NotificationView from(Notification notification) {
        return new NotificationView(
                notification.getId(),
                notification.getType().name(),
                notification.getType().getLabel(),
                notification.getMessage(),
                notification.getLink(),
                notification.isRead(),
                notification.getCreatedAt() == null ? "" : notification.getCreatedAt().format(FORMAT));
    }
}