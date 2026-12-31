package com.clinic.notification;

import com.clinic.notification.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class NotificationApplication implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(NotificationApplication.class);

    @Autowired
    private NotificationService notificationService;

    public static void main(String[] args) {
        SpringApplication.run(NotificationApplication.class, args);
    }

    @Override
    public void run(String... args) {
        log.info("Notification service started. Listening for Kafka events...");
        log.info("Topics: appointment.scheduled, appointment.cancelled");
    }
}
