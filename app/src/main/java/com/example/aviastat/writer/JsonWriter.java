package com.example.aviastat.writer;

import com.example.aviastat.model.*;
import java.io.*;
import java.nio.file.*;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class JsonWriter implements DataWriter {
    @Override
    public void write(FlightData data, String filePath) throws IOException {
        try {
            Path path = Path.of(filePath);
            Path parent = path.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }

            StringBuilder json = new StringBuilder();
            writeFlightData(json, data, 0);
            Files.writeString(path, json.toString());
        } catch (Exception e) {
            throw new IOException("Error writing JSON file: " + filePath, e);
        }
    }
    
    private void writeFlightData(StringBuilder json, FlightData data, int indent) {
        json.append("{\n");
        String indentStr = "  ".repeat(indent + 1);
        
        json.append(indentStr).append("\"flight_specialists\": [\n");
        List<FlightSpecialist> specialists = new ArrayList<>(data.getFlightSpecialists().values());

        for (int i = 0; i < specialists.size(); i++) {
            writeSpecialist(json, specialists.get(i), indent + 2);
            if (i < specialists.size() - 1) json.append(",");
            json.append("\n");
        }
        json.append(indentStr).append("  ]\n");
        
        json.append("  ".repeat(indent)).append("}");
    }
    
    private void writeSpecialist(StringBuilder json, FlightSpecialist specialist, int indent) {
        String indentStr = "  ".repeat(indent);
        json.append(indentStr).append("{\n");
        json.append(indentStr).append("  \"id\": ").append(specialist.getId()).append(",\n");
        json.append(indentStr).append("  \"full_name\": \"").append(specialist.getFullName()).append("\",\n");
        json.append(indentStr).append("  \"position\": \"").append(specialist.getPosition()).append("\",\n");
        json.append(indentStr).append("  \"time_data\": [\n");


        List<MonthData> timeDatas = new ArrayList<>(specialist.getTimeData().values());

        for (int i = 0; i < specialist.getTimeData().size(); i++) {
            writeTimeData(json, timeDatas.get(i), indent + 2);
            if (i < specialist.getTimeData().size() - 1) json.append(",");
            json.append("\n");
        }
        json.append(indentStr).append("  ]\n");

        json.append(indentStr).append("}");
    }

    private void writeTimeData(StringBuilder json, MonthData monthData, int indent) {
        Duration totalWorkTime = monthData.getWorkTimes().values().stream()
        .map(WorkTime::getWorkTime).reduce(Duration.ZERO, Duration::plus);

        String indentStr = "  ".repeat(indent);
        json.append(indentStr).append("{\n");
        json.append(indentStr).append("  \"year_month\": \"").append(monthData.getYearMonth()).append("\",\n");
        json.append(indentStr).append("  \"total_work_time\": \"").append(durationToString(totalWorkTime)).append("\",\n");
        json.append(indentStr).append("  \"marks\": ");
        writeJsonArray(json, monthData.getMarks(), indent + 1);
        json.append(indentStr).append("}");
    }

    private void writeJsonArray(StringBuilder json, List<String> items, int indent) {
        if (items.isEmpty()) {
            json.append("[]");
            return;
        }
        
        String indentStr = "  ".repeat(indent);
        json.append("[\n");
        for (int i = 0; i < items.size(); i++) {
            json.append(indentStr).append("  \"").append(items.get(i)).append("\"");
            if (i < items.size() - 1) json.append(",");
            json.append("\n");
        }
        json.append(indentStr).append("]\n");
    }

    private String durationToString(Duration duration) {
        String formatted = String.format("%02d:%02d:%02d", 
                duration.toHours(), 
                duration.toMinutesPart(), 
                duration.toSecondsPart());
        return formatted;
    }

    @Override
    public String getFormat() {
        return "json";
    }
}