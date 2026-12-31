package com.clinic.notification.kafka;

import com.clinic.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class AppointmentEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(AppointmentEventConsumer.class);

    @Autowired
    private NotificationService notificationService;

    @KafkaListener(topics = "appointment.scheduled", groupId = "notification-group")
    public void handleScheduled(String message) {
        log.info("Received SCHEDULED event: {}", message);
        notificationService.processScheduled(message);
    }

    @KafkaListener(topics = "appointment.cancelled", groupId = "notification-group")
    public void handleCancelled(String message) {
        log.info("Received CANCELLED event: {}", message);
        notificationService.processCancelled(message);
    }
}
