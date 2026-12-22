package com.example.sportbookingapp;

public class TimeSlot {
    public enum Status {
        AVAILABLE,
        BOOKED,
        SELECTED
    }

    private final String timeLabel;
    private final int pricePerHour;
    private Status status;

    public TimeSlot(String timeLabel, int pricePerHour, Status status) {
        this.timeLabel = timeLabel;
        this.pricePerHour = pricePerHour;
        this.status = status;
    }

    public String getTimeLabel() {
        return timeLabel;
    }

    public int getPricePerHour() {
        return pricePerHour;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}