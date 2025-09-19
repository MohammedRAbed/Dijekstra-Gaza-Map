package com.example.dijkstragui.Model;

public class Edge {
    public String source, target;
    public double weight;

    public Edge(String target, double weight) {
        this.target = target;
        this.weight = weight;
    }

}
