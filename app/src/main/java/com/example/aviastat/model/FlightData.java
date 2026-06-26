package com.example.aviastat.model;

import java.util.List;
import java.util.Map;

public class FlightData {
    private Map<Integer, FlightSpecialist> flightSpecialists;
    private List<Flight> flights;

    public FlightData() {
    }

    public Map<Integer, FlightSpecialist> getFlightSpecialists() {
        return flightSpecialists;
    }

    public void setFlightSpecialists(Map<Integer, FlightSpecialist> flightSpecialists) {
        this.flightSpecialists = flightSpecialists;
    }

    public List<Flight> getFlights() {
        return flights;
    }

    public void setFlights(List<Flight> flights) {
        this.flights = flights;
    }

    @Override
    public String toString() {
        return "FlightData {" +
                " flightSpecialists=" + flightSpecialists +
                ", flights=" + flights +
                " }";
    }
}
