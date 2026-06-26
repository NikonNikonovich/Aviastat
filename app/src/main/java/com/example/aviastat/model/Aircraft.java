package com.example.aviastat.model;

public class Aircraft {
    private String type;
    private String number;

    public Aircraft() {
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    @Override
    public String toString() {
        return "Aircraft {" +
                " type=" + type +
                ", number=" + number +
                " }";
    }
}
