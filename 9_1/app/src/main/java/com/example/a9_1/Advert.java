package com.example.a9_1;

public class Advert {
    private int id;
    private String type;
    private String name;
    private String phone;
    private String description;
    private String date;
    private String location;
    private double latitude;
    private double longitude;

    public Advert(int id, String type, String name, String phone, String description,
                  String date, String location, double latitude, double longitude) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.phone = phone;
        this.description = description;
        this.date = date;
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Advert(String type, String name, String phone, String description,
                  String date, String location, double latitude, double longitude) {
        this(-1, type, name, phone, description, date, location, latitude, longitude);
    }

    public int getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getDescription() {
        return description;
    }

    public String getDate() {
        return date;
    }

    public String getLocation() {
        return location;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    @Override
    public String toString() {
        return type + " - " + name + "\n" + description + "\n" + location + "\n" + date;
    }
}
