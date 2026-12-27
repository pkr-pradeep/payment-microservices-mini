package com.visaflow.notification.service;

import com.visaflow.notification.dto.CreateNotificationRequest;
import com.visaflow.notification.dto.NotificationResponse;
import com.visaflow.notification.entity.NotificationEntity;
import com.visaflow.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final NotificationRepository notifications;

    public NotificationService(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    public NotificationResponse send(CreateNotificationRequest request) {
        NotificationEntity notification = notifications.save(new NotificationEntity(
                request.transactionId(), request.destination(), request.message()));
        log.info("Simulated notification {} for transaction {}",
                notification.getId(), notification.getTransactionId());
        return new NotificationResponse(notification.getId(), notification.getTransactionId(),
                notification.getDestination(), notification.getMessage(),
                notification.getStatus(), notification.getCreatedAt());
    }
}
