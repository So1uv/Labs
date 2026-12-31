package com.clinic.notification;

import com.clinic.notification.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NotificationServiceTest {

    private NotificationService service;

    @BeforeEach
    void setUp() {
        service = new NotificationService();
    }

    @Test
    void processScheduled_validMessage_addsToLog() {
        String json = "{\"event\":\"SCHEDULED\",\"appointmentId\":1," +
            "\"patientName\":\"Іванов Іван\",\"doctorName\":\"Петров П.П.\"," +
            "\"specialization\":\"Терапевт\",\"time\":\"2026-06-10T10:00:00\"}";

        service.processScheduled(json);

        List<String> log = service.getNotificationLog();
        assertEquals(1, log.size());
        assertTrue(log.get(0).contains("ЗАПИС"));
        assertTrue(log.get(0).contains("Іванов Іван"));
        assertTrue(log.get(0).contains("Петров П.П."));
    }

    @Test
    void processCancelled_validMessage_addsToLog() {
        String json = "{\"event\":\"CANCELLED\",\"appointmentId\":1," +
            "\"patientName\":\"Іванов Іван\",\"doctorName\":\"Петров П.П.\"," +
            "\"specialization\":\"Терапевт\",\"time\":\"2026-06-10T10:00:00\"}";

        service.processCancelled(json);

        List<String> log = service.getNotificationLog();
        assertEquals(1, log.size());
        assertTrue(log.get(0).contains("СКАСУВАННЯ"));
        assertTrue(log.get(0).contains("Іванов Іван"));
    }

    @Test
    void processScheduled_invalidJson_doesNotThrow() {
        assertDoesNotThrow(() -> service.processScheduled("not-json"));
        assertTrue(service.getNotificationLog().isEmpty());
    }

    @Test
    void multipleEvents_allLoggedInOrder() {
        String scheduled = "{\"event\":\"SCHEDULED\",\"appointmentId\":1," +
            "\"patientName\":\"Петренко О.\",\"doctorName\":\"Сидорова Г.І.\"," +
            "\"specialization\":\"Кардіолог\",\"time\":\"2026-06-10T09:00:00\"}";
        String cancelled = "{\"event\":\"CANCELLED\",\"appointmentId\":2," +
            "\"patientName\":\"Коваль М.\",\"doctorName\":\"Петров П.П.\"," +
            "\"specialization\":\"Терапевт\",\"time\":\"2026-06-10T14:00:00\"}";

        service.processScheduled(scheduled);
        service.processCancelled(cancelled);

        List<String> log = service.getNotificationLog();
        assertEquals(2, log.size());
        assertTrue(log.get(0).contains("ЗАПИС"));
        assertTrue(log.get(1).contains("СКАСУВАННЯ"));
    }
}
