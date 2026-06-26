package com.example.aviastat.model;

import java.time.LocalDateTime;

public class Departure {
    private String airport;
    // Допустим, всё время в файле указано по мск
    // для сохранения точности вычислений
    private LocalDateTime time;

    public Departure() {
    }

    public String getAirport() {
        return airport;
    }

    public void setAirport(String airport) {
        this.airport = airport;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }

    @Override
    public String toString() {
        return "Departure {" +
                " airport=" + airport +
                ", time=" + time +
                " }";
    }
}
