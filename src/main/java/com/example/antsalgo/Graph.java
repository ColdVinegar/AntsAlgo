package com.example.antsalgo;

import java.util.ArrayList;
import java.util.List;

public class Graph {
    private final List<Node> nodes = new ArrayList<>();
    private final List<Edge> edges = new ArrayList<>();
    private Edge[][] adjacency;

    public void addNode(Node n){nodes.add(n);}

    public void buildGraph(double pheromone, double defaultEdgeLength){
        int n = nodes.size();
        adjacency = new Edge[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == j) continue;
                Node a = nodes.get(i), b = nodes.get(j);
                Edge e = new Edge(a, b, defaultEdgeLength, pheromone);
                adjacency[i][j] = e;
                edges.add(e);
            }
        }
    }

    public void clear() {
        nodes.clear();
        edges.clear();
        adjacency = null;
    }

    public void rebuildGraph(double[][] matrix, double pheromone) {
        int n = matrix.length;
        adjacency = new Edge[n][n];
        edges.clear();
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i == j) continue;
                double w = matrix[i][j];
                if (w <= 0) continue; // нет ребра
                Node a = nodes.get(i), b = nodes.get(j);
                Edge e = new Edge(a, b, w, pheromone);
                adjacency[i][j] = e;
                edges.add(e);
            }
        }
    }

    public void addNodeAt(double x, double y) {
        nodes.add(new Node(nodes.size(), x, y));
    }

    public boolean removeNode(int id) {
        nodes.remove(id);
        for (int i = 0; i < nodes.size(); i++) {
            Node old = nodes.get(i);
            nodes.set(i, new Node(i, old.getX(), old.getY()));
        }
        if (adjacency != null) {
            int n = nodes.size();
            Edge[][] newAdj = new Edge[n][n];
            List<Edge> newEdges = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (i == j) continue;
                    Edge old = adjacency[i][j];
                    double w   = (old == null) ? 0 : old.getWeight();
                    double tau = (old == null) ? 0 : old.getPheromone();
                    if (w > 0) {
                        Edge e = new Edge(nodes.get(i), nodes.get(j), w, tau);
                        newAdj[i][j] = e;
                        newEdges.add(e);
                    }
                }
            }
            adjacency = newAdj;
            edges.clear();
            edges.addAll(newEdges);
        }
        return true;
    }

    public Edge getEdge(int i, int j){return adjacency[i][j];}
    public List<Node> getNodes(){return nodes;}
    public List<Edge> getEdges(){return edges;}
    public int size(){return nodes.size();}
}
