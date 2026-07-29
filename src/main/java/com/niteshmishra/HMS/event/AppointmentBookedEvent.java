package com.niteshmishra.HMS.event;

import com.niteshmishra.HMS.entity.Appointment;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class AppointmentBookedEvent extends ApplicationEvent {

    private final Appointment appointment;
    private final boolean rescheduled;

    public AppointmentBookedEvent(Object source, Appointment appointment, boolean rescheduled) {
        super(source);
        this.appointment = appointment;
        this.rescheduled = rescheduled;
    }
}