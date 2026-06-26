package com.example.aviastat.model;

public class CrewMember {
    private int specialistId;
    private String role;

    public CrewMember() {
    }

    public int getSpecialistId() {
        return specialistId;
    }

    public void setSpecialistId(int specialistId) {
        this.specialistId = specialistId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return "CrewMember {" +
                " specialistId=" + specialistId +
                ", role=" + role +
                " }";
    }
}
