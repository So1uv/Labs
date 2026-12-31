package com.clinic.admin.kafka;

import com.clinic.admin.model.Appointment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class AppointmentEventProducer {

    private static final Logger log = LoggerFactory.getLogger(AppointmentEventProducer.class);
    private static final String TOPIC_SCHEDULED = "appointment.scheduled";
    private static final String TOPIC_CANCELLED = "appointment.cancelled";

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    public void sendAppointmentScheduled(Appointment appointment) {
        String message = buildMessage("SCHEDULED", appointment);
        kafkaTemplate.send(TOPIC_SCHEDULED, String.valueOf(appointment.getId()), message);
        log.info("Sent SCHEDULED event for appointment id={}", appointment.getId());
    }

    public void sendAppointmentCancelled(Appointment appointment) {
        String message = buildMessage("CANCELLED", appointment);
        kafkaTemplate.send(TOPIC_CANCELLED, String.valueOf(appointment.getId()), message);
        log.info("Sent CANCELLED event for appointment id={}", appointment.getId());
    }

    private String buildMessage(String eventType, Appointment a) {
        return String.format(
            "{\"event\":\"%s\",\"appointmentId\":%d,\"patientName\":\"%s\"," +
            "\"doctorName\":\"%s\",\"specialization\":\"%s\",\"time\":\"%s\"}",
            eventType, a.getId(), a.getPatient().getFullName(),
            a.getDoctorName(), a.getSpecialization(), a.getAppointmentTime()
        );
    }
}
