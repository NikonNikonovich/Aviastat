package com.example.aviastat.converter;

import com.example.aviastat.model.*;
import java.util.*;
import java.util.stream.Collectors;
import java.time.*;
import java.time.temporal.WeekFields;

public class DataConverter {
    public void convert(FlightData data) {
        timeCalculating(data);
        addMarks(data);
    }
    
    private void timeCalculating(FlightData data) {
        Map<Integer, FlightSpecialist> specialists = data.getFlightSpecialists();
        List<Flight> flights = data.getFlights();

        for (Flight flight : flights) {
            List<CrewMember> crew = flight.getCrew();
            LocalDateTime begin = flight.getDeparture().getTime();
            LocalDateTime end = flight.getArrival().getTime();
            LocalDate firstDate = begin.toLocalDate();
            LocalDate secondDate = end.toLocalDate();
            YearMonth firstYearMonth = YearMonth.from(firstDate);
            YearMonth secondYearMonth = YearMonth.from(secondDate);
            Duration firstDuration = null;
            Duration secondDuration = null;
            boolean eqMonth = true;

            if (firstDate.equals(secondDate)) {
                firstDuration = Duration.between(begin.toLocalTime(), end.toLocalTime());
            } else {
                firstDuration = Duration.between(
                    begin.toLocalTime(), 
                    LocalTime.MAX
                ).plus(Duration.ofSeconds(1));
                
                secondDuration = Duration.between(
                    LocalTime.MIN, 
                    end.toLocalTime()
                );
                eqMonth = Month.from(firstDate) == Month.from(secondDate);
            }

            for (CrewMember member : crew) {
                FlightSpecialist specialist = specialists.get(member.getSpecialistId());
                Map<YearMonth, MonthData> dataMap = specialist.getTimeData();
                MonthData firstData = dataMap.get(firstYearMonth);
                MonthData secondData = null;
                WorkTime firstWorkTime = null;
                WorkTime secondWorkTime = null;
                if (!eqMonth) secondData = dataMap.get(secondYearMonth);

                if (secondDuration == null) {
                    firstWorkTime = new WorkTime();
                    firstWorkTime.setDate(secondDate);
                    firstWorkTime.setWorkTime(firstDuration);
                } else {
                    firstWorkTime = new WorkTime();
                    firstWorkTime.setDate(firstDate);
                    firstWorkTime.setWorkTime(firstDuration);

                    secondWorkTime = new WorkTime();
                    secondWorkTime.setDate(secondDate);
                    secondWorkTime.setWorkTime(secondDuration);
                }

                if (firstData == null) {
                    firstData = new MonthData();
                    firstData.setYearMonth(firstYearMonth);
                    Map<LocalDate, WorkTime> firstWorkTimes = firstData.getWorkTimes();
                    firstWorkTimes.put(firstDate, firstWorkTime);

                    if (eqMonth && secondDuration != null) {
                        Map<LocalDate, WorkTime> secondWorkTimes = firstData.getWorkTimes();
                        secondWorkTimes.put(secondDate, secondWorkTime);
                    }
                    dataMap.put(firstYearMonth, firstData);

                } else {
                    Map<LocalDate, WorkTime> workTimes = firstData.getWorkTimes();
                    WorkTime workTime = workTimes.get(firstDate);
                    if (workTime == null) {
                        workTimes.put(firstDate, firstWorkTime);
                        workTime = firstWorkTime;
                    }
                    else workTime.addWorkTime(firstDuration);

                    if (eqMonth && secondDuration != null) {
                        workTime = workTimes.get(secondDate);
                        if (workTime == null) {
                            workTimes.put(secondDate, secondWorkTime);
                            workTime = secondWorkTime;
                        }
                        else workTime.addWorkTime(secondDuration);
                    }
                }

                if (!eqMonth) {
                    if (secondData == null) {
                        secondData = new MonthData();
                        secondData.setYearMonth(secondYearMonth);
                        Map<LocalDate, WorkTime> secondWorkTimes = secondData.getWorkTimes();
                        secondWorkTimes.put(secondDate, secondWorkTime);
                        dataMap.put(secondYearMonth, secondData);
                    } else {
                        Map<LocalDate, WorkTime> secondWorkTimes = secondData.getWorkTimes();
                        WorkTime workTime = secondWorkTimes.get(secondDate);
                        workTime.addWorkTime(secondDuration);
                    }
                }
            }
            
        }
    }

    private void addMarks(FlightData data) {
        Map<Integer, FlightSpecialist> specialists = data.getFlightSpecialists();

        for (FlightSpecialist specialist : specialists.values()) {
            Map<YearMonth, MonthData> monthesData = specialist.getTimeData();

            for (MonthData monthData : monthesData.values()) {
                Map<LocalDate, WorkTime> workTimes = monthData.getWorkTimes();

                boolean dailyOvertime = workTimes.values().stream()
                    .anyMatch(wt -> wt.getWorkTime().toSeconds() > Duration.ofHours(8).toSeconds());
                
                long totalWorkTime = workTimes.values().stream()
                    .mapToLong(wt -> wt.getWorkTime().toSeconds()).sum();

                boolean weeklyOvertime = workTimes.entrySet().stream()
                    .collect(Collectors.groupingBy(
                        entry -> {
                            LocalDate date = entry.getKey();
                            int weekNumber = date.get(WeekFields.ISO.weekOfWeekBasedYear());
                            int weekYear = date.get(WeekFields.ISO.weekBasedYear());
                            return weekYear * 100 + weekNumber;
                        },
                        Collectors.summingLong(entry -> entry.getValue().getWorkTime().toSeconds())
                    ))
                    .values().stream()
                    .anyMatch(weekTime -> weekTime > Duration.ofHours(36).toSeconds());

                boolean monthlyOvertime = totalWorkTime > Duration.ofHours(80).toSeconds();

                if (monthlyOvertime) monthData.addMark("Monthly overtime");
                if (weeklyOvertime) monthData.addMark("Weekly overtime");
                if (dailyOvertime) monthData.addMark("Daily overtime");
            }

        }
    } 
}