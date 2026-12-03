package com.example.antsalgo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AntsAlgo {
    private final Graph graph;
    private final int antCount;
    private final int iterations;
    private final double alpha;
    private final double beta;
    private final double rho;
    private final double initPheromone;
    private final Random rnd;

    private final List<Ant> ants = new ArrayList<>();

    private List<Integer> bestTour = new ArrayList<>();
    private double bestLength = Double.MAX_VALUE;

    private List<List<List<Integer>>> history = new ArrayList<>();

    public AntsAlgo(Graph graph, int antCount, int iterations, double alpha, double beta, double rho, double pheromone, Random rnd) {
        this.graph = graph;
        this.antCount = antCount;
        this.iterations = iterations;
        this.alpha = alpha;
        this.beta = beta;
        this.rho = rho;
        this.initPheromone = pheromone;
        this.rnd = rnd;

        for (int i = 0; i < antCount; i++)
            ants.add(new Ant(i, graph, alpha, beta, rnd));
    }

    public void run(){
        for (int it = 0; it < iterations; it++){
            for (Ant ant : ants) {
                ant.runRoute();
                if (ant.getTourLength() < bestLength){
                    bestLength = ant.getTourLength();
                    bestTour = new ArrayList<>(ant.getTour());
                }
            }

            for (Edge e : graph.getEdges()) e.evaporate(rho);

            for (Ant ant : ants) ant.placePheromone();

            List<List<Integer>> step = new ArrayList<>();
            for (Ant a : ants) step.add(new ArrayList<>(a.getTour()));
            history.add(step);
        }
    }

    public void resetHistory(){this.history = null;}

    public List<Integer> getBestRoute(){return bestTour;}
    public double getBestLength(){return bestLength;}
    public List<List<List<Integer>>> getHistory(){return history;}
}
