package com.propertyflow.propertyflow.service;

import com.propertyflow.propertyflow.model.Lead;
import com.propertyflow.propertyflow.model.NotificationType;
import com.propertyflow.propertyflow.model.User;
import com.propertyflow.propertyflow.repository.LeadRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class FollowUpReminderService {

    private final LeadRepository leadRepository;
    private final NotificationService notificationService;
    private final Set<String> sent = ConcurrentHashMap.newKeySet();

    public FollowUpReminderService(LeadRepository leadRepository, NotificationService notificationService) {
        this.leadRepository = leadRepository;
        this.notificationService = notificationService;
    }

    @Scheduled(initialDelay = 20000, fixedRate = 900000)
    @Transactional
    public void sendReminders() {
        for (Lead lead : leadRepository.findAllByOrderByCreatedAtDesc()) {
            if (lead.getStage().isClosed()) {
                continue;
            }
            if (lead.isDueToday()) {
                remind(lead, "due", "Follow-up due today");
            } else if (lead.isOverdue()) {
                remind(lead, "overdue", "Follow-up overdue");
            }
        }
    }

    private void remind(Lead lead, String kind, String prefix) {
        String key = kind + "-" + lead.getId() + "-" + LocalDate.now();
        if (!sent.add(key)) {
            return;
        }
        User agent = lead.getAgent();
        notificationService.publish(agent, NotificationType.FOLLOW_UP,
                prefix + ": " + lead.getClient().getFullName(), "/leads");
    }
}