package com.clinic.notification;

import com.clinic.notification.kafka.AppointmentEventConsumer;
import com.clinic.notification.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.TestPropertySource;

import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringBootTest
@EmbeddedKafka(
    partitions = 1,
    topics = {"appointment.scheduled", "appointment.cancelled"},
    brokerProperties = {"listeners=PLAINTEXT://localhost:9093", "port=9093"}
)
@TestPropertySource(properties = {
    "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
    "spring.kafka.consumer.auto-offset-reset=earliest"
})
class KafkaIntegrationTest {

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    private NotificationService notificationService;

    @Test
    void scheduledEvent_receivedAndLogged() throws InterruptedException {
        String message = "{\"event\":\"SCHEDULED\",\"appointmentId\":100," +
            "\"patientName\":\"Тест Пацієнт\",\"doctorName\":\"Тест Лікар\"," +
            "\"specialization\":\"Тест\",\"time\":\"2026-06-10T10:00:00\"}";

        kafkaTemplate.send("appointment.scheduled", "100", message);

        await().atMost(5, TimeUnit.SECONDS)
            .until(() -> !notificationService.getNotificationLog().isEmpty());

        assertFalse(notificationService.getNotificationLog().isEmpty());
    }
}
