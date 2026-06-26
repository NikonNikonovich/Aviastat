package com.example.aviastat.model;

import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

public class FlightSpecialist {
    private int id;
    private String fullName;
    private String position;
    private Map<YearMonth, MonthData> timeData;

    public FlightSpecialist() {
        timeData = new HashMap<YearMonth, MonthData>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public Map<YearMonth, MonthData> getTimeData() {
        return timeData;
    }

    public void setTimeData(Map<YearMonth, MonthData> timeData) {
        this.timeData = timeData;
    }

    @Override
    public String toString() {
        return "FlightSpecialist {" +
                " id=" + id +
                ", fullName=" + fullName +
                ", position=" + position +
                ", timeData=" + timeData +
                " }";
    }
}
