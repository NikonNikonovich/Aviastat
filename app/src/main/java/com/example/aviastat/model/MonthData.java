package com.example.aviastat.model;

import java.time.YearMonth;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

public class MonthData {
    private YearMonth yearMonth;
    private Map<LocalDate, WorkTime> workTimes;
    private List<String> marks;

    public MonthData() {
        workTimes = new HashMap<LocalDate, WorkTime>();
        marks = new ArrayList<String>();
    }

    public YearMonth getYearMonth() {
        return yearMonth;
    }

    public void setYearMonth(YearMonth newYearMonth) {
        yearMonth = newYearMonth;
    }

    public Map<LocalDate, WorkTime> getWorkTimes() {
        return workTimes;
    }

    public void setWorkTimes(Map<LocalDate, WorkTime> newWorkTimes) {
        workTimes = newWorkTimes;
    }

    public List<String> getMarks() {
        return marks;
    }

    public void setMark(List<String> marks) {
        this.marks = marks;
    }

    public void addMark(String newMark) {
        marks.add(newMark);
    }

    @Override
    public String toString() {
        return "MonthData {" +
                " yearMonth=" + yearMonth +
                ", workTimes=" + workTimes +
                ", marks=" + marks +
                " }";
    }
}
