package com.propertyflow.propertyflow.service;

import com.propertyflow.propertyflow.dto.NotificationView;
import com.propertyflow.propertyflow.model.Notification;
import com.propertyflow.propertyflow.model.NotificationType;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class NotificationService {

    private static final long STREAM_TIMEOUT_MS = 30L * 60L * 1000L;

    private final NotificationRepository notificationRepository;
    private final Map<Long, List<SseEmitter>> emitters = new ConcurrentHashMap<>();

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public SseEmitter subscribe(User user) {
        SseEmitter emitter = new SseEmitter(STREAM_TIMEOUT_MS);
        List<SseEmitter> userEmitters = emitters.computeIfAbsent(user.getId(), id -> new CopyOnWriteArrayList<>());
        userEmitters.add(emitter);

        Runnable cleanup = () -> userEmitters.remove(emitter);
        emitter.onCompletion(cleanup);
        emitter.onTimeout(cleanup);
        emitter.onError(error -> cleanup.run());

        try {
            emitter.send(SseEmitter.event().name("connected").data(unreadCount(user)));
        } catch (IOException | IllegalStateException e) {
            cleanup.run();
        }
        return emitter;
    }

    @Transactional
    public void publish(User recipient, NotificationType type, String message, String link) {
        if (recipient == null) {
            return;
        }
        Notification saved = notificationRepository.save(new Notification(recipient, type, message, link));
        push(recipient.getId(), NotificationView.from(saved));
    }

    @Transactional(readOnly = true)
    public List<NotificationView> recent(User user) {
        return notificationRepository.findTop20ByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(NotificationView::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public long unreadCount(User user) {
        return notificationRepository.countByUserAndReadFalse(user);
    }

    @Transactional
    public void markAllRead(User user) {
        for (Notification notification : notificationRepository.findByUserAndReadFalse(user)) {
            notification.markRead();
        }
    }

    public void broadcastPropertyStatus(Long propertyId, String status) {
        Map<String, Object> payload = Map.of("id", propertyId, "status", status);
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    pushToEveryone("property-status", payload);
                }
            });
        } else {
            pushToEveryone("property-status", payload);
        }
    }

    private void pushToEveryone(String eventName, Object payload) {
        for (List<SseEmitter> userEmitters : emitters.values()) {
            for (SseEmitter emitter : userEmitters) {
                try {
                    emitter.send(SseEmitter.event().name(eventName).data(payload));
                } catch (IOException | IllegalStateException e) {
                    userEmitters.remove(emitter);
                }
            }
        }
    }

    private void push(Long userId, NotificationView view) {
        List<SseEmitter> userEmitters = emitters.get(userId);
        if (userEmitters == null) {
            return;
        }
        for (SseEmitter emitter : userEmitters) {
            try {
                emitter.send(SseEmitter.event().name("notification").data(view));
            } catch (IOException | IllegalStateException e) {
                userEmitters.remove(emitter);
            }
        }
    }
}