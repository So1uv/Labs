package com.clinic.notification.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final ObjectMapper mapper = new ObjectMapper();
    private final List<String> notificationLog = Collections.synchronizedList(new ArrayList<>());

    public void processScheduled(String jsonMessage) {
        try {
            JsonNode node = mapper.readTree(jsonMessage);
            String patient = node.get("patientName").asText();
            String doctor  = node.get("doctorName").asText();
            String spec    = node.get("specialization").asText();
            String time    = node.get("time").asText();

            String notification = String.format(
                "[ЗАПИС] Пацієнт '%s' записаний до лікаря '%s' (%s) на %s",
                patient, doctor, spec, formatTime(time));

            log.info(notification);
            notificationLog.add(notification);
        } catch (Exception e) {
            log.error("Failed to process scheduled event: {}", e.getMessage());
        }
    }

    public void processCancelled(String jsonMessage) {
        try {
            JsonNode node = mapper.readTree(jsonMessage);
            String patient = node.get("patientName").asText();
            String doctor  = node.get("doctorName").asText();
            String time    = node.get("time").asText();

            String notification = String.format(
                "[СКАСУВАННЯ] Запис пацієнта '%s' до лікаря '%s' на %s скасовано",
                patient, doctor, formatTime(time));

            log.info(notification);
            notificationLog.add(notification);
        } catch (Exception e) {
            log.error("Failed to process cancelled event: {}", e.getMessage());
        }
    }

    private String formatTime(String isoTime) {
        try {
            LocalDateTime dt = LocalDateTime.parse(isoTime);
            return dt.format(FMT);
        } catch (Exception e) {
            return isoTime;
        }
    }

    public List<String> getNotificationLog() {
        return Collections.unmodifiableList(notificationLog);
    }
}
