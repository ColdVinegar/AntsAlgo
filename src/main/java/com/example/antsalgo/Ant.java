package com.example.antsalgo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Ant {
    private final int id;
    private final Graph graph;
    private final Random rnd;

    private final List<Integer> route = new ArrayList<>();
    private boolean[] visited;
    private double routeLength;

    private double alpha;
    private double beta;

    public Ant(int id, Graph graph, double alpha, double beta, Random rnd){
        this.id = id;
        this.graph = graph;
        this.alpha = alpha;
        this.beta = beta;
        this.rnd = rnd;
    }

    public void startRoute(){
        int n = graph.size();
        visited = new boolean[n];
        route.clear();
        routeLength = 0.0;

        int start = rnd.nextInt(n);
        route.add(start);
        visited[start] = true;
    }

    public boolean step(){
        int current = route.get(route.size() - 1);
        int n = graph.size();

        double[] cuteness = new double[n];
        double sum = 0.0;
        boolean any = false;

        for (int j = 0; j < n; j++) {
            if (visited[j]) continue;
            Edge e = graph.getEdge(current, j);
            double tau = e.getPheromone();
            double eta = 1.0 / e.getWeight();
            cuteness[j] = Math.pow(tau, alpha) * Math.pow(eta, beta);
            sum += cuteness[j];
            any = true;
        }

        if (!any) return false;

        double r = rnd.nextDouble() * sum;
        double acc = 0.0;
        int next = -1;
        for (int j = 0; j < n; j++) {
            if (visited[j]) continue;
            acc += cuteness[j];
            if (r <= acc) { next = j; break; }
        }
        if (next == -1) {
            for (int j = 0; j < n; j++) if (!visited[j]) { next = j; break; }
        }

        Edge e = graph.getEdge(current, next);
        routeLength += e.getWeight();
        route.add(next);
        visited[next] = true;
        return true;
    }

    public void closeRoute(){
        if (route.size() < 2) return;
        int first = route.get(0);
        int last  = route.get(route.size() - 1);
        Edge e = graph.getEdge(last, first);
        routeLength += e.getWeight();
    }

    public void runRoute(){
        startRoute();
        while(step()){}
        closeRoute();
    }

    public void placePheromone(){
        if (routeLength <= 0) return;
        double delta = 1.0 / routeLength;
        for (int i = 0; i < route.size() - 1; i++) {
            Edge e = graph.getEdge(route.get(i), route.get(i + 1));
            e.place(delta);
        }
        int first = route.get(0);
        int last  = route.get(route.size() - 1);
        graph.getEdge(last, first).place(delta);
    }

    public int getId(){return id;}
    public List<Integer> getTour(){return route;}
    public double getTourLength(){return routeLength;}
}
