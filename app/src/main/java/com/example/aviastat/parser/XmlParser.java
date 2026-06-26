package com.example.aviastat.parser;

import com.example.aviastat.model.*;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class XmlParser implements DataParser {
    @Override
    public FlightData parse(String filePath) throws IOException {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(new File(filePath));            
            return parseFlightData(document.getDocumentElement());
        } catch (Exception e) {
            throw new IOException("Error parsing XML file: " + filePath, e);
        }
    }
    
    private FlightData parseFlightData(Element root) {
        FlightData data = new FlightData();
        
        // Лётные специалисты
        NodeList specialistsNodes = root.getElementsByTagName("flight_specialists");
        if (specialistsNodes.getLength() > 0) {
            Element specialistsElement = (Element) specialistsNodes.item(0);
            NodeList specNodes = specialistsElement.getElementsByTagName("specialist");
            Map<Integer, FlightSpecialist> specialists = new HashMap<>();
            
            for (int i = 0; i < specNodes.getLength(); i++) {
                Element specialistElement = (Element) specNodes.item(i);
                FlightSpecialist specialist = new FlightSpecialist();
                int id = Integer.parseInt(getElementText(specialistElement, "id"));
                specialist.setId(id);
                specialist.setFullName(getElementText(specialistElement, "full_name"));
                specialist.setPosition(getElementText(specialistElement, "position"));
                specialists.put(id, specialist);
            }
            data.setFlightSpecialists(specialists);
        }
        
        // Перелёты
        NodeList flightsNodes = root.getElementsByTagName("flights");
        if (flightsNodes.getLength() > 0) {
            Element flightsElement = (Element) flightsNodes.item(0);
            NodeList flNodes = flightsElement.getElementsByTagName("flight");
            List<Flight> flights = new ArrayList<>();
            
            for (int i = 0; i < flNodes.getLength(); i++) {
                flights.add(parseFlight((Element) flNodes.item(i)));
            }
            data.setFlights(flights);
        }
        
        return data;
    }
    
    private Flight parseFlight(Element flightElement) {
        Flight flight = new Flight();
        flight.setFlightId(getElementText(flightElement, "flight_id"));
        
        // Самолёт
        Element aircraftElement = (Element) flightElement.getElementsByTagName("aircraft").item(0);
        Aircraft aircraft = new Aircraft();
        aircraft.setType(getElementText(aircraftElement, "type"));
        aircraft.setNumber(getElementText(aircraftElement, "number"));
        flight.setAircraft(aircraft);
        
        // Отправление
        Element departureElement = (Element) flightElement.getElementsByTagName("departure").item(0);
        Departure departure = new Departure();
        departure.setAirport(getElementText(departureElement, "airport"));
        departure.setTime(LocalDateTime.parse(getElementText(departureElement, "time")));
        flight.setDeparture(departure);
        
        // Прибытие
        Element arrivalElement = (Element) flightElement.getElementsByTagName("arrival").item(0);
        Arrival arrival = new Arrival();
        arrival.setAirport(getElementText(arrivalElement, "airport"));
        arrival.setTime(LocalDateTime.parse(getElementText(arrivalElement, "time")));
        flight.setArrival(arrival);
        
        // Экипаж
        NodeList crewNodes = flightElement.getElementsByTagName("crew");
        if (crewNodes.getLength() > 0) {
            Element crewElement = (Element) crewNodes.item(0);
            NodeList memberNodes = crewElement.getElementsByTagName("member");
            List<CrewMember> crew = new ArrayList<>();
            
            for (int i = 0; i < memberNodes.getLength(); i++) {
                Element memberElement = (Element) memberNodes.item(i);
                CrewMember member = new CrewMember();
                member.setSpecialistId(Integer.parseInt(getElementText(memberElement, "specialist_id")));
                member.setRole(getElementText(memberElement, "role"));
                crew.add(member);
            }
            flight.setCrew(crew);
        }
        
        return flight;
    }
    
    private String getElementText(Element el, String tagName) {
        NodeList nodeList = el.getElementsByTagName(tagName);
        if (nodeList.getLength() > 0) {
            return nodeList.item(0).getTextContent();
        }
        return "";
    }
    
    @Override
    public String getFormat() {
        return "xml";
    }
}