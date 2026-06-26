package com.example.aviastat.writer;

import com.example.aviastat.model.*;
import java.io.*;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

public class XmlWriter implements DataWriter {
    @Override
    public void write(FlightData data, String filePath) throws IOException {
        try {
            Path path = Path.of(filePath);
            Path parent = path.getParent();
            if (parent != null && !Files.exists(parent)) {
                Files.createDirectories(parent);
            }

            StringBuilder xml = new StringBuilder();
            xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writeFlightData(xml, data, 0);
            Files.writeString(path, xml.toString());
        } catch (Exception e) {
            throw new IOException("Error writing XML file: " + filePath, e);
        }
    }
    
    private void writeFlightData(StringBuilder xml, FlightData data, int indent) {
        String indentStr = "  ".repeat(indent);
        
        xml.append(indentStr).append("<flightData>\n");
        
        List<FlightSpecialist> specialists = new ArrayList<>(data.getFlightSpecialists().values());
        for (FlightSpecialist specialist : specialists) {
            writeSpecialist(xml, specialist, indent + 1);
        }
        
        xml.append(indentStr).append("</flightData>");
    }
    
    private void writeSpecialist(StringBuilder xml, FlightSpecialist specialist, int indent) {
        String indentStr = "  ".repeat(indent);
        
        xml.append(indentStr).append("<specialist>\n");
        xml.append(indentStr).append("  <id>")
            .append(specialist.getId()).append("</id>\n");
        xml.append(indentStr).append("  <full_name>")
            .append(specialist.getFullName()).append("</full_name>\n");
        xml.append(indentStr).append("  <position>")
            .append(specialist.getPosition()).append("</position>\n");

        List<MonthData> timeDatas = new ArrayList<>(specialist.getTimeData().values());
        if (!timeDatas.isEmpty()) {
            xml.append(indentStr).append("  <time_data>\n");
            for (MonthData monthData : timeDatas) {
                writeTimeData(xml, monthData, indent + 2);
            }
            xml.append(indentStr).append("  </time_data>\n");
        }
        
        xml.append(indentStr).append("</specialist>\n");
    }

    private void writeTimeData(StringBuilder xml, MonthData monthData, int indent) {
        Duration totalWorkTime = monthData.getWorkTimes().values().stream()
            .map(WorkTime::getWorkTime)
            .reduce(Duration.ZERO, Duration::plus);

        String indentStr = "  ".repeat(indent);
        
        xml.append(indentStr).append("<month_data>\n");
        xml.append(indentStr).append("  <year_month>")
            .append(monthData.getYearMonth())
            .append("</year_month>\n");
        xml.append(indentStr).append("  <total_work_time>")
            .append(durationToString(totalWorkTime))
            .append("</total_work_time>\n");
        
        List<String> marks = monthData.getMarks();
        if (!marks.isEmpty()) {
            xml.append(indentStr).append("  <marks>")
                .append(marks.stream()
                    .collect(Collectors.joining(", ")))
                .append("</marks>\n");
        }
        xml.append(indentStr).append("</month_data>\n");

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
        return "xml";
    }
}