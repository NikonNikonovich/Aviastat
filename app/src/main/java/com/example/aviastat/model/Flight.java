package com.example.aviastat.model;

import java.util.List;

public class Flight {
    private String flightId;
    private Aircraft aircraft;
    private Departure departure;
    private Arrival arrival;
    private List<CrewMember> crew;

    public Flight() {
    }

    public String getFlightId() {
        return flightId;
    }

    public void setFlightId(String flightId) {
        this.flightId = flightId;
    }

    public Aircraft getAircraft() {
        return aircraft;
    }

    public void setAircraft(Aircraft aircraft) {
        this.aircraft = aircraft;
    }

    public Departure getDeparture() {
        return departure;
    }

    public void setDeparture(Departure departure) {
        this.departure = departure;
    }

    public Arrival getArrival() {
        return arrival;
    }

    public void setArrival(Arrival arrival) {
        this.arrival = arrival;
    }

    public List<CrewMember> getCrew() {
        return crew;
    }

    public void setCrew(List<CrewMember> crew) {
        this.crew = crew;
    }

    @Override
    public String toString() {
        return "Flight {" +
                " flightId=" + flightId +
                ", aircraft=" + aircraft +
                ", departure=" + departure +
                ", arrival=" + arrival +
                ", crew=" + crew +
                " }";
    }
}
