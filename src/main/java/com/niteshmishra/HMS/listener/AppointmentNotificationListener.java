package com.niteshmishra.HMS.listener;

import com.niteshmishra.HMS.entity.Appointment;
import com.niteshmishra.HMS.event.AppointmentBookedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AppointmentNotificationListener {

    @Async
    @EventListener
    public void handleAppointmentBooked(AppointmentBookedEvent event) {

        Appointment appointment = event.getAppointment();
        String action = event.isRescheduled() ? "rescheduled" : "booked";

        // Simulate "sending" a notification — starting simple, with structured logging.
        log.info("""
                --- NOTIFICATION ---
                Appointment {}!
                Patient: {} {} ({})
                Doctor: {} {}
                Date/Time: {}
                Reason: {}
                ---------------------""",
                action,
                appointment.getPatient().getFirstName(),
                appointment.getPatient().getLastName(),
                appointment.getPatient().getEmail(),
                appointment.getDoctor().getFirstName(),
                appointment.getDoctor().getLastName(),
                appointment.getAppointmentDateTime(),
                appointment.getReasonForVisit()
        );
    }
}