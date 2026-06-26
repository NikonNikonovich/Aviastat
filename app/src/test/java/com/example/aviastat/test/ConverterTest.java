package com.example.aviastat.test;

import com.example.aviastat.converter.DataConverter;
import com.example.aviastat.model.*;
import java.time.*;
import java.util.*;

public class ConverterTest {
    private int testsPassed = 0;
    private int testsFailed = 0;
    
    public static void main(String[] args) {
        ConverterTest test = new ConverterTest();
        test.runAllTests();
        test.printSummary();
    }
    
    public void runAllTests() {
        System.out.println("=== DataConverter Unit Tests ===\n");
        
        testSameDayFlight();
        testOvernightFlight();
        testMultipleFlights();
        testOvertimeMarks();
        testDifferentMonths();
    }
    
    // ==================== ТЕСТЫ ====================
    
    private void testSameDayFlight() {
        System.out.println("Test 1: Same day flight calculation");
        
        try {
            FlightData data = createFlightData(
                "AF001",
                LocalDateTime.of(2026, 5, 19, 10, 0),
                LocalDateTime.of(2026, 5, 19, 14, 0),
                1
            );
            
            DataConverter converter = new DataConverter();
            converter.convert(data);
            
            FlightSpecialist specialist = data.getFlightSpecialists().get(1);
            Map<YearMonth, MonthData> timeData = specialist.getTimeData();
            
            MonthData mayData = timeData.get(YearMonth.of(2026, 5));
            assertNotNull(mayData, "MonthData for May should exist");
            
            LocalDate date = LocalDate.of(2026, 5, 19);
            WorkTime workTime = mayData.getWorkTimes().get(date);
            assertNotNull(workTime, "WorkTime for May 19 should exist");
            
            long expectedSeconds = Duration.ofHours(4).toSeconds();
            long actualSeconds = workTime.getWorkTime().toSeconds();
            assertEquals(expectedSeconds, actualSeconds, "Work time should be 4 hours");
            
            System.out.println("  Passed - Same day flight: " + durationToString(workTime.getWorkTime()));
            testsPassed++;
            
        } catch (AssertionError e) {
            System.out.println("  Failed: " + e.getMessage());
            testsFailed++;
        } catch (Exception e) {
            System.out.println("  Error: " + e.getMessage());
            testsFailed++;
        }
    }
    
    private void testOvernightFlight() {
        System.out.println("Test 2: Overnight flight");
        
        try {
            FlightData data = createFlightData(
                "AF002",
                LocalDateTime.of(2026, 5, 19, 22, 0),
                LocalDateTime.of(2026, 5, 20, 6, 0),
                1
            );
            
            DataConverter converter = new DataConverter();
            converter.convert(data);
            
            FlightSpecialist specialist = data.getFlightSpecialists().get(1);
            Map<YearMonth, MonthData> timeData = specialist.getTimeData();
            
            MonthData mayData = timeData.get(YearMonth.of(2026, 5));
            assertNotNull(mayData, "May data should exist");
            
            LocalDate mayDate = LocalDate.of(2026, 5, 19);
            WorkTime mayWorkTime = mayData.getWorkTimes().get(mayDate);
            assertNotNull(mayWorkTime, "WorkTime for May 19 should exist");
            assertEquals(Duration.ofHours(2).toSeconds(), 
                        mayWorkTime.getWorkTime().toSeconds(), 
                        "May 19 should have 2 hours");
            
            LocalDate juneDate = LocalDate.of(2026, 5, 20);
            WorkTime juneWorkTime = mayData.getWorkTimes().get(juneDate);
            assertNotNull(juneWorkTime, "WorkTime for May 20 should exist");
            assertEquals(Duration.ofHours(6).toSeconds(), 
                        juneWorkTime.getWorkTime().toSeconds(), 
                        "May 20 should have 6 hours");
            
            System.out.println("  Passed - Overnight flight: May 19: " + 
                durationToString(mayWorkTime.getWorkTime()) + ", May 20: " + 
                durationToString(juneWorkTime.getWorkTime()));
            testsPassed++;
            
        } catch (AssertionError e) {
            System.out.println("  Failed: " + e.getMessage());
            testsFailed++;
        } catch (Exception e) {
            System.out.println("  Error: " + e.getMessage());
            testsFailed++;
        }
    }
    
    private void testMultipleFlights() {
        System.out.println("Test 3: Multiple flights for same specialist");
        
        try {
            FlightData data = new FlightData();
            
            FlightSpecialist specialist = new FlightSpecialist();
            specialist.setId(1);
            specialist.setFullName("Иван Иванов");
            specialist.setPosition("Пилот");
            data.setFlightSpecialists(Map.of(1, specialist));
            
            List<Flight> flights = new ArrayList<>();
            flights.add(createFlight("AF001", 
                LocalDateTime.of(2026, 5, 19, 10, 0),
                LocalDateTime.of(2026, 5, 19, 14, 0),
                1));
            flights.add(createFlight("AF002", 
                LocalDateTime.of(2026, 5, 20, 8, 0),
                LocalDateTime.of(2026, 5, 20, 12, 0),
                1));
            flights.add(createFlight("AF003", 
                LocalDateTime.of(2026, 5, 21, 15, 0),
                LocalDateTime.of(2026, 5, 21, 19, 0),
                1));
            data.setFlights(flights);
            
            DataConverter converter = new DataConverter();
            converter.convert(data);
            
            Map<YearMonth, MonthData> timeData = specialist.getTimeData();
            MonthData mayData = timeData.get(YearMonth.of(2026, 5));
            assertNotNull(mayData, "May data should exist");
            
            long totalSeconds = mayData.getWorkTimes().values().stream()
                .mapToLong(wt -> wt.getWorkTime().toSeconds())
                .sum();
            
            long expectedSeconds = Duration.ofHours(12).toSeconds();
            assertEquals(expectedSeconds, totalSeconds, "Total work time should be 12 hours");
            
            assertEquals(3, mayData.getWorkTimes().size(), "Should have 3 work days");
            
            System.out.println("  Passed - Multiple flights: Total " + 
                durationToString(Duration.ofSeconds(totalSeconds)) + 
                " over " + mayData.getWorkTimes().size() + " days");
            testsPassed++;
            
        } catch (AssertionError e) {
            System.out.println("  Failed: " + e.getMessage());
            testsFailed++;
        } catch (Exception e) {
            System.out.println("  Error: " + e.getMessage());
            testsFailed++;
        }
    }
    
    private void testOvertimeMarks() {
        System.out.println("Test 4: Overtime marks detection");
        
        try {
            FlightData data = new FlightData();
            
            FlightSpecialist specialist = new FlightSpecialist();
            specialist.setId(1);
            data.setFlightSpecialists(Map.of(1, specialist));
            
            List<Flight> flights = new ArrayList<>();
            for (int i = 1; i <= 10; i++) {
                flights.add(createFlight("AF" + String.format("%03d", i),
                    LocalDateTime.of(2026, 4, i, 8, 0),
                    LocalDateTime.of(2026, 4, i, 18, 0),
                    1));
            }
            data.setFlights(flights);
            
            DataConverter converter = new DataConverter();
            converter.convert(data);
            
            MonthData monthData = specialist.getTimeData().get(YearMonth.of(2026, 4));
            assertNotNull(monthData, "Month data should exist");
            
            List<String> marks = monthData.getMarks();
            
            boolean hasDaily = marks.contains("Daily overtime");
            boolean hasWeekly = marks.contains("Weekly overtime");
            boolean hasMonthly = marks.contains("Monthly overtime");
            
            assertTrue(hasDaily, "Should have daily overtime mark");
            assertTrue(hasWeekly, "Should have weekly overtime mark");
            assertTrue(hasMonthly, "Should have monthly overtime mark");
            
            System.out.println("  Passed - Overtime marks: " + String.join(", ", marks));
            testsPassed++;
            
        } catch (AssertionError e) {
            System.out.println("  Failed: " + e.getMessage());
            testsFailed++;
        } catch (Exception e) {
            System.out.println("  Error: " + e.getMessage());
            testsFailed++;
        }
    }
    
    private void testDifferentMonths() {
        System.out.println("Test 5: Flight crossing month boundary");
        
        try {
            FlightData data = createFlightData(
                "AF009",
                LocalDateTime.of(2026, 5, 31, 22, 0),
                LocalDateTime.of(2026, 6, 1, 6, 0),
                1
            );
            
            DataConverter converter = new DataConverter();
            converter.convert(data);
            
            FlightSpecialist specialist = data.getFlightSpecialists().get(1);
            Map<YearMonth, MonthData> timeData = specialist.getTimeData();
            
            MonthData mayData = timeData.get(YearMonth.of(2026, 5));
            assertNotNull(mayData, "May data should exist");
            WorkTime mayWorkTime = mayData.getWorkTimes().get(LocalDate.of(2026, 5, 31));
            assertNotNull(mayWorkTime, "May 31 work time should exist");
            assertEquals(Duration.ofHours(2).toSeconds(), 
                        mayWorkTime.getWorkTime().toSeconds(),
                        "May should have 2 hours");
            
            MonthData juneData = timeData.get(YearMonth.of(2026, 6));
            assertNotNull(juneData, "June data should exist");
            WorkTime juneWorkTime = juneData.getWorkTimes().get(LocalDate.of(2026, 6, 1));
            assertNotNull(juneWorkTime, "June 1 work time should exist");
            assertEquals(Duration.ofHours(6).toSeconds(), 
                        juneWorkTime.getWorkTime().toSeconds(),
                        "June should have 6 hours");
            
            System.out.println("  Passed - Month boundary: May: " + 
                durationToString(mayWorkTime.getWorkTime()) + ", June: " + 
                durationToString(juneWorkTime.getWorkTime()));
            testsPassed++;
            
        } catch (AssertionError e) {
            System.out.println("  Failed: " + e.getMessage());
            testsFailed++;
        } catch (Exception e) {
            System.out.println("  Error: " + e.getMessage());
            testsFailed++;
        }
    }
    
    // ==================== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ====================
    
    private FlightData createFlightData(String flightId, LocalDateTime departure, 
                                        LocalDateTime arrival, int specialistId) {
        FlightData data = new FlightData();
        
        FlightSpecialist specialist = new FlightSpecialist();
        specialist.setId(specialistId);
        data.setFlightSpecialists(Map.of(specialistId, specialist));
        
        Flight flight = createFlight(flightId, departure, arrival, specialistId);
        data.setFlights(List.of(flight));
        
        return data;
    }
    
    private Flight createFlight(String flightId, LocalDateTime departure, 
                                LocalDateTime arrival, int specialistId) {
        Flight flight = new Flight();
        flight.setFlightId(flightId);
        
        Departure dep = new Departure();
        dep.setAirport("Курумоч");
        dep.setTime(departure);
        flight.setDeparture(dep);
        
        Arrival arr = new Arrival();
        arr.setAirport("Шереметьево");
        arr.setTime(arrival);
        flight.setArrival(arr);
        
        List<CrewMember> crew = new ArrayList<>();
        CrewMember member = new CrewMember();
        member.setSpecialistId(specialistId);
        member.setRole("Пилот");
        crew.add(member);
        flight.setCrew(crew);
        
        return flight;
    }
    
    private String durationToString(Duration duration) {
        return String.format("%02d:%02d:%02d",
            duration.toHours(),
            duration.toMinutesPart(),
            duration.toSecondsPart()
        );
    }
    
    // ==================== ASSERTIONS ====================
    
    private void assertTrue(boolean condition, String message) {
        if (!condition)
            throw new AssertionError(message);
    }
    
    private void assertEquals(long expected, long actual, String message) {
        if (expected != actual)
            throw new AssertionError(message + " - Expected: " + expected + ", Actual: " + actual);
    }
    
    private void assertNotNull(Object obj, String message) {
        if (obj == null)
            throw new AssertionError(message + " - Object is null");
    }



        
    private void printSummary() {
        System.out.println("\n=== Test Summary ===");
        System.out.println("Passed: " + testsPassed);
        System.out.println("Failed: " + testsFailed);
        System.out.println("Total: " + (testsPassed + testsFailed));
        
        if (testsFailed == 0)
            System.out.println("\nAll tests passed successfully!");
        else
            System.out.println("\nSome tests failed!");
    }
}