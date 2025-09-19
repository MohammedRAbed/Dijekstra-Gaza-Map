package com.example.dijkstragui.Model;

public class City implements Comparable<City>{
    public String name;
    public double latitude;
    public double longitude;
    public double distance = Double.MAX_VALUE;
    public String predecessor = "";

    public City(String name, double latitude, double longitude) {
        this.name = name;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public int compareTo(City other) {
        return Double.compare(this.distance, other.distance);
    }

}
