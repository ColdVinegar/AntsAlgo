package com.example.antsalgo;

public class Edge {
    private final Node from;
    private final Node to;
    private double weight;
    private double pheromone;

    public Edge(Node from, Node to, double weight, double pheromone){
        this.from = from;
        this.to = to;
        this.weight = weight;
        this.pheromone = pheromone;
    }

    public Node getFrom(){return from;}
    public Node getTo(){return to;}
    public double getWeight(){return weight;}
    public double getPheromone(){return pheromone;}

    public void setPheromone(double val){this.pheromone = val;}
    public void setWeight(double val){this.weight = val;}

    public void evaporate(double rho){
        this.pheromone *= (1.0 - rho);
    }

    public void place(double val){
        this.pheromone += val;
    }

}
