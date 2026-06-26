package com.example.aviastat.parser;

import com.example.aviastat.model.*;
import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JsonParser implements DataParser {
    @Override
    public FlightData parse(String filePath) throws IOException {
        try {
            String content = Files.readString(Path.of(filePath));
            return parseFlightData(content.trim());
        } catch (Exception e) {
            throw new IOException("Error parsing JSON file: " + filePath, e);
        }
    }

    private FlightData parseFlightData(String json) {
        FlightData data = new FlightData();

        // Лётные специалисты
        String specialistsJson = extractArray(json, "flight_specialists");
        if (specialistsJson != null) {
            Map<Integer, FlightSpecialist> specialists = new HashMap<>();
            List<String> items = splitJsonArray(specialistsJson);

            for (String item : items) {
                FlightSpecialist specialist = new FlightSpecialist();
                int id = extractInt(item, "id");
                specialist.setId(id);
                specialist.setFullName(extractString(item, "full_name"));
                specialist.setPosition(extractString(item, "position"));
                specialists.put(id, specialist);
            }
            data.setFlightSpecialists(specialists);
        }

        // Перелёты
        String flightsJson = extractArray(json, "flights");
        if (flightsJson != null) {
            List<Flight> flights = new ArrayList<>();
            List<String> items = splitJsonArray(flightsJson);

            for (String item : items) {
                flights.add(parseFlight(item));
            }
            data.setFlights(flights);
        }

        return data;
    }

    private Flight parseFlight(String json) {
        Flight flight = new Flight();
        flight.setFlightId(extractString(json, "flight_id"));

        // Самолёт
        String aircraftJson = extractObject(json, "aircraft");
        if (aircraftJson != null) {
            Aircraft aircraft = new Aircraft();
            aircraft.setType(extractString(aircraftJson, "type"));
            aircraft.setNumber(extractString(aircraftJson, "number"));
            flight.setAircraft(aircraft);
        }

        DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

        // Отправление
        String departureJson = extractObject(json, "departure");
        if (departureJson != null) {
            Departure departure = new Departure();
            departure.setAirport(extractString(departureJson, "airport"));

            String timeStr = extractString(departureJson, "time");
            departure.setTime(LocalDateTime.parse(timeStr, FORMATTER));

            flight.setDeparture(departure);
        }

        // Прибытие
        String arrivalJson = extractObject(json, "arrival");
        if (arrivalJson != null) {
            Arrival arrival = new Arrival();
            arrival.setAirport(extractString(arrivalJson, "airport"));

            String timeStr = extractString(arrivalJson, "time");
            arrival.setTime(LocalDateTime.parse(timeStr, FORMATTER));

            flight.setArrival(arrival);
        }

        // Экипаж
        String crewJson = extractArray(json, "crew");
        if (crewJson != null) {
            List<CrewMember> crew = new ArrayList<>();
            List<String> items = splitJsonArray(crewJson);

            for (String item : items) {
                CrewMember member = new CrewMember();
                member.setSpecialistId(extractInt(item, "specialist_id"));
                member.setRole(extractString(item, "role"));
                crew.add(member);
            }
            flight.setCrew(crew);
        }

        return flight;
    }

    private String extractArray(String json, String key) {
        String searchKey = '\"' + key + '\"';
        int keyIndex = json.indexOf(searchKey);
        if (keyIndex == -1) return null;

        int colonIndex = json.indexOf(":", keyIndex);
        if (colonIndex == -1) return null;

        int startBracket = json.indexOf("[", colonIndex);
        if (startBracket == -1) return null;

        return extractBrackets(json, startBracket, '[', ']');
    }

    private String extractObject(String json, String key) {
        String searchKey = '\"' + key + '\"';
        int keyIndex = json.indexOf(searchKey);
        if (keyIndex == -1) return null;

        int colonIndex = json.indexOf(":", keyIndex);
        if (colonIndex == -1) return null;

        int startBrace = json.indexOf("{", colonIndex);
        if (startBrace == -1) return null;

        return extractBrackets(json, startBrace, '{', '}');
    }

    private String extractBrackets(String json, int start, char open, char close) {
        int depth = 0;
        int pos = start;

        do {
            char c = json.charAt(pos);
            if (c == open) depth++;
            else if (c == close) depth--;
            pos++;
        } while (depth > 0 && pos < json.length());

        return json.substring(start, pos);
    }

    private String extractString(String json, String key) {
        String searchKey = '\"' + key + '\"';
        int keyIndex = json.indexOf(searchKey);
        if (keyIndex == -1) return null;

        int colonIndex = json.indexOf(":", keyIndex);
        if (colonIndex == -1) return null;

        int startQuote = json.indexOf("\"", colonIndex);
        if (startQuote == -1) return null;

        int endQuote = json.indexOf("\"", startQuote + 1);
        if (endQuote == -1) return null;

        return json.substring(startQuote + 1, endQuote);
    }

    private int extractInt(String json, String key) {
        String searchKey = '\"' + key + '\"';
        int keyIndex = json.indexOf(searchKey);
        if (keyIndex == -1) return 0;

        int colonIndex = json.indexOf(":", keyIndex);
        if (colonIndex == -1) return 0;

        int start = colonIndex + 1;
        while (start < json.length() && Character.isWhitespace(json.charAt(start))) {
            start++;
        }

        StringBuilder number = new StringBuilder();
        while (start < json.length() && (Character.isDigit(json.charAt(start)) || json.charAt(start) == '-')) {
            number.append(json.charAt(start));
            start++;
        }

        try {
            return Integer.parseInt(number.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private List<String> splitJsonArray(String arrayJson) {
        List<String> items = new ArrayList<>();
        String content = arrayJson.substring(1, arrayJson.length() - 1).trim();
        if (content.isEmpty()) return items;

        int depth = 0;
        int start = 0;
        boolean inString = false;

        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);

            if (c == '"' && (i == 0 || content.charAt(i - 1) != '\\')) {
                inString = !inString;
            }
            if (!inString) {
                if (c == '{' || c == '[') depth++;
                else if (c == '}' || c == ']') depth--;
                else if (c == ',' && depth == 0) {
                    items.add(content.substring(start, i).trim());
                    start = i + 1;
                }
            }
        }
        if (start < content.length()) {
            items.add(content.substring(start).trim());
        }
        return items;
    }

    @Override
    public String getFormat() {
        return "json";
    }
}