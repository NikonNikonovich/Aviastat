package com.example.aviastat.model;

import java.time.LocalDate;
import java.time.Duration;

public class WorkTime {
    private LocalDate date;
    private Duration workTime;

    public WorkTime() {
        workTime = Duration.ZERO;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate newDate) {
        date = newDate;
    }

    public Duration getWorkTime() {
        return workTime;
    }

    public void setWorkTime(Duration newTime) {
        workTime = newTime;
    }

    public void addWorkTime(Duration time) {
        workTime = workTime.plus(time);
    }

    @Override
    public String toString() {
        return "WorkTime {" +
                " date=" + date +
                ", workTime=" + workTime +
                " }";
    }
}
