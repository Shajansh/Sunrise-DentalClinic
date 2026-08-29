package com.sunrisedental.model;

import java.time.LocalTime;

/**
 * Represents one appointment slot in a doctor's daily schedule.
 */
public class DoctorAvailabilitySlot {

    private LocalTime time;
    private boolean available;
    private boolean requestedSlot;
    private boolean past;
    private boolean breakTime;


    public DoctorAvailabilitySlot() {
    }


    public DoctorAvailabilitySlot(
            LocalTime time,
            boolean available,
            boolean requestedSlot,
            boolean past,
            boolean breakTime
    ) {

        this.time = time;
        this.available = available;
        this.requestedSlot = requestedSlot;
        this.past = past;
        this.breakTime = breakTime;
    }


    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }


    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }


    public boolean isRequestedSlot() {
        return requestedSlot;
    }

    public void setRequestedSlot(boolean requestedSlot) {
        this.requestedSlot = requestedSlot;
    }


    public boolean isPast() {
        return past;
    }

    public void setPast(boolean past) {
        this.past = past;
    }


    public boolean isBreakTime() {
        return breakTime;
    }

    public void setBreakTime(boolean breakTime) {
        this.breakTime = breakTime;
    }
}