package com.example.antsalgo;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import javafx.scene.paint.Color;
import javafx.util.converter.DefaultStringConverter;

import java.util.Random;

public class HelloController{
    @FXML private BorderPane rootPane;
    @FXML private TabPane mainTabPane;
    @FXML private Tab graphTab;
    @FXML private Tab tableTab;
    @FXML private AnchorPane graphContainer;
    @FXML private Canvas graphCanvas;
    @FXML private VBox tableTabRoot;

    @FXML private Label adjacencyLabel;
    @FXML private TableView<TableControl> adjacencyTable;
    @FXML private HBox tableButtonsBox;
    @FXML private Button addNodeButton;
    @FXML private Button removeNodeButton;
    @FXML private Button applyMatrixButton;
    @FXML private Button randomMatrixButton;
    @FXML private Button resetMatrixButton;

    @FXML private ScrollPane settingsScrollPane;
    @FXML private VBox settingsBox;
    @FXML private Label algorithmParamsHeader;

    @FXML private Label antCountLabel;
    @FXML private Spinner<Integer> antCountSpinner;

    @FXML private Label iterationsLabel;
    @FXML private Spinner<Integer> iterationsSpinner;

    @FXML private Label alphaLabel;
    @FXML private Slider alphaSlider;

    @FXML private Label betaLabel;
    @FXML private Slider betaSlider;

    @FXML private Label rhoLabel;
    @FXML private Slider rhoSlider;

    @FXML private Label initialPheromoneLabel;
    @FXML private Slider initialPheromoneSlider;

    @FXML private Label controlsHeader;
    @FXML private Button startButton;
    @FXML private Button pauseButton;
    @FXML private Button resetButton;
    @FXML private Button showBestButton;

    @FXML private Label statusLabel;

    private Graph graph;
    private static final int DEFAULT_NODES = 5;
    private static final double DEFAULT_EDGE_LENGTH = 200.0;
    private static final double INITIAL_PHEROMONE = 0.1;
    private static final int MIN_NODES = 2;

    private final ObservableList<TableControl> rows = FXCollections.observableArrayList();
    private final Random rnd = new Random(42);

    private int antCount;
    private int iterations;
    private double alpha;
    private double beta;
    private double rho;
    private double initialPheromone;

    private javafx.animation.AnimationTimer animationTimer;
    private int    currentFrame = 0;
    private boolean animationRunning = false;
    private boolean animationPaused  = false;
    private long   lastFrameTime = 0;
    private static final long FRAME_INTERVAL_NS = 80_000_000L;

    AntsAlgo aa;

    @FXML
    public void initialize(){
        graph = new Graph();
        buildDefaultGraph();
        rebuildTable();

        applyMatrixButton.setOnAction(e -> onApplyMatrix());
        resetMatrixButton.setOnAction(e -> onResetMatrix());
        randomMatrixButton.setOnAction(e -> onRandomMatrix());
        addNodeButton.setOnAction(e -> onAddNode());
        removeNodeButton.setOnAction(e -> onRemoveNode());

        startButton.setOnAction(e -> onStart());
        pauseButton.setOnAction(e -> onPause());
        resetButton.setOnAction(e -> onReset());
        showBestButton.setOnAction(e -> onShowBest());

        alphaSlider.valueProperty().addListener((obs, o, n) ->
                alphaLabel.setText(String.format("α(влияние феромона): %.2f", n.doubleValue())));
        betaSlider.valueProperty().addListener((obs, o, n) ->
                betaLabel.setText(String.format("β(влияние расстояния): %.2f", n.doubleValue())));
        rhoSlider.valueProperty().addListener((obs, o, n) ->
                rhoLabel.setText(String.format("ρ(испарение феромона): %.2f", n.doubleValue())));
        initialPheromoneSlider.valueProperty().addListener((obs, o, n) ->
                initialPheromoneLabel.setText(String.format("Начальный феромон: %.2f", n.doubleValue())));

        antCountSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 500, 10));
        iterationsSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5000, 200));

        antCountSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 500, 10));
        iterationsSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5000, 200));

        antCountSpinner.valueProperty().addListener((obs, o, n) -> {
            antCount = (n == null) ? 1 : n;
        });
        iterationsSpinner.valueProperty().addListener((obs, o, n) -> {
            iterations = (n == null) ? 1 : n;
        });

        alphaSlider.valueProperty().addListener((obs, o, n) -> {
            alpha = n.doubleValue();
            alphaLabel.setText(String.format("α (влияние феромона): %.2f", alpha));
        });
        betaSlider.valueProperty().addListener((obs, o, n) -> {
            beta = n.doubleValue();
            betaLabel.setText(String.format("β (влияние расстояния): %.2f", beta));
        });
        rhoSlider.valueProperty().addListener((obs, o, n) -> {
            rho = n.doubleValue();
            rhoLabel.setText(String.format("ρ (испарение феромона): %.2f", rho));
        });
        initialPheromoneSlider.valueProperty().addListener((obs, o, n) -> {
            initialPheromone = n.doubleValue();
            initialPheromoneLabel.setText(String.format("Начальный феромон: %.2f", initialPheromone));
        });

        Platform.runLater(() ->{
            layoutNodesOnCircle();
            drawScene();
        });

        readParameters();
        aa = new AntsAlgo(graph, antCount, iterations, alpha, beta, rho, initialPheromone, rnd);
        initAnimation();
    }

    private boolean readParameters() {
       Integer ac = antCountSpinner.getValue();
        Integer it = iterationsSpinner.getValue();

        try {
            antCountSpinner.increment(0);
        } catch (Exception ignored) {
        }
        try {
            iterationsSpinner.increment(0);
        } catch (Exception ignored) {
        }
        ac = antCountSpinner.getValue();
        it = iterationsSpinner.getValue();

        antCount = (ac == null) ? 1 : ac;
        iterations = (it == null) ? 1 : it;
        alpha = alphaSlider.getValue();
        beta = betaSlider.getValue();
        rho = rhoSlider.getValue();
        initialPheromone = initialPheromoneSlider.getValue();

        return true;
    }

    private void initAnimation() {
        animationTimer = new javafx.animation.AnimationTimer() {
            @Override
            public void handle(long now) {
                if (!animationRunning || animationPaused) return;
                if (now - lastFrameTime < FRAME_INTERVAL_NS) return;
                lastFrameTime = now;

                var history = aa.getHistory();
                if (history == null || history.isEmpty()) {
                    stopAnimation();
                    return;
                }
                currentFrame++;
                if (currentFrame >= history.size()) {
                    currentFrame = history.size() - 1;
                    stopAnimation();
                    statusLabel.setText("Анимация завершена. Лучшая длина: "
                            + String.format("%.2f", aa.getBestLength()));
                    return;
                }
                drawScene();
                statusLabel.setText("Итерация " + (currentFrame + 1) + " / " + history.size());
            }
        };
        animationTimer.start();
    }

    private void onStart(){
        readParameters();
        aa = new AntsAlgo(graph, antCount, iterations, alpha, beta, rho, initialPheromone, rnd);
        aa.run();
        currentFrame = 0;
        animationRunning = true;
        animationPaused  = false;
        lastFrameTime = 0;
        drawScene();
        statusLabel.setText("Анимация: кадр 1 / " + aa.getHistory().size());
    }

    private void onPause() {
        if (!animationRunning) return;
        animationPaused = !animationPaused;
        statusLabel.setText(animationPaused ? "Пауза" : "Продолжение");
    }

    private void onReset() {
        animationRunning = false;
        animationPaused  = false;
        aa = null;

        buildDefaultGraph();
        Platform.runLater(() -> {
            layoutNodesOnCircle();
            rebuildTable();
            drawScene();
            statusLabel.setText("Сброшено.");
        });
    }

    private void stopAnimation() {
        animationRunning = false;
        animationPaused  = false;
        aa.resetHistory();
        drawScene();
    }

    private void onShowBest() {
        if (aa == null || aa.getBestRoute() == null || aa.getBestRoute().isEmpty()) {
            statusLabel.setText("Сначала запустите алгоритм.");
            return;
        }
        animationRunning = false;
        animationPaused  = false;

        drawScene();
        var gc = graphCanvas.getGraphicsContext2D();
        gc.setStroke(Color.web("#E3C056"));
        gc.setLineWidth(3.5);

        var route = aa.getBestRoute();
        for (int i = 0; i < route.size() - 1; i++) {
            Node n1 = graph.getNodes().get(route.get(i));
            Node n2 = graph.getNodes().get(route.get(i + 1));
            gc.strokeLine(n1.getX(), n1.getY(), n2.getX(), n2.getY());
        }
        Node nf = graph.getNodes().get(route.get(0));
        Node nl = graph.getNodes().get(route.get(route.size() - 1));
        gc.strokeLine(nl.getX(), nl.getY(), nf.getX(), nf.getY());

        statusLabel.setText("Лучший маршрут: " + route
                + ", длина = " + String.format("%.2f", aa.getBestLength()));
    }

    private void layoutNodesOnCircle(){
        int n = graph.size();
        if(n == 0) return;
        double w = graphCanvas.getWidth(),  h = graphCanvas.getHeight();
        if(w <= 0 || h <= 0) return;
        double cx = w / 2, cy = h / 2;
        double R  = Math.max(50, Math.min(cx, cy) * 0.8);
        for(int i = 0; i < n; i++){
            Node nd = graph.getNodes().get(i);
            double angle = -Math.PI / 2 + 2 * Math.PI * i / n;
            nd.setX(cx + R * Math.cos(angle));
            nd.setY(cy + R * Math.sin(angle));
        }
    }

    private void rebuildTable(){
        rows.clear();
        setupTableColumns();
        refreshTableFromGraph();
    }

    private void buildDefaultGraph(){
        graph.clear();
        for(int i = 0; i < DEFAULT_NODES; i++) graph.addNodeAt(0, 0);
        graph.buildGraph(INITIAL_PHEROMONE, DEFAULT_EDGE_LENGTH);
    }

    private void buildRandomGraph(){
        for(Edge e: graph.getEdges()){
            e.setWeight(rnd.nextInt(490)+10);
        }
    }

    private void setupTableColumns(){
        adjacencyTable.getColumns().clear();
        adjacencyTable.setEditable(true);

        int n = graph.size();

        TableColumn<TableControl, String> headerCol = new TableColumn<>("№");
        headerCol.setCellValueFactory(cd ->
                new SimpleStringProperty(String.valueOf(rows.indexOf(cd.getValue()) + 1)));
        headerCol.setEditable(false);
        headerCol.setPrefWidth(40);
        adjacencyTable.getColumns().add(headerCol);

        for(int j = 0; j < n; j++){
            final int col = j;
            TableColumn<TableControl, String> tc = new TableColumn<>("v" +(j + 1));

            tc.setCellValueFactory(cd -> cd.getValue().cellProperty(col));

            tc.setCellFactory(column ->
                    new TextFieldTableCell<TableControl, String>(
                            new DefaultStringConverter()
                    ){
                @Override
                public void startEdit(){

                    int row = getIndex();
                    if(row < 0 || col <= row) return;
                    super.startEdit();
                }

                @Override
                public void updateItem(String item, boolean empty){
                    super.updateItem(item, empty);
                    int row = getIndex();

                    if(!empty && row >= 0 && col <= row){
                        setText("");
                    } else{
                        setEditable(true);
                        setStyle("");
                    }
                }
            });

            tc.setOnEditCommit(evt ->{
                int rowIdx = rows.indexOf(evt.getRowValue());

                if(rowIdx < 0 || col <= rowIdx){
                    return;
                }

                String v = evt.getNewValue() == null
                        ? ""
                        : evt.getNewValue().trim().replace(',', '.');

                try{
                    double d = v.isEmpty() ? 0.0 : Double.parseDouble(v);

                    if(d < 0) d = 0.0;

                    evt.getRowValue().setCell(
                            col,
                            d == 0.0 ? "0" : String.format("%.1f", d)
                    );

                } catch(NumberFormatException ex){
                    evt.getRowValue().setCell(col, "0");
                }
            });
            tc.setPrefWidth(60);
            tc.setEditable(true);
            adjacencyTable.getColumns().add(tc);
        }
        adjacencyTable.setItems(rows);
    }

    private void refreshTableFromGraph(){
        int n = graph.size();
        rows.clear();
        for(int i = 0; i < n; i++){
            TableControl r = new TableControl(n);
            for(int j = 0; j < n; j++){
                if(j <= i){
                    r.setCell(j, "");
                    continue;
                }
                Edge e = graph.getEdge(i, j);
                double w = (e == null) ? 0.0 : e.getWeight();
                r.setCell(j, w > 0 ? String.format("%.1f", w) : "0");
            }
            rows.add(r);
        }
        adjacencyTable.refresh();
    }

    private void onApplyMatrix(){
        int n = rows.size();
        if(n == 0) return;

        double[][] m = new double[n][n];
        for(int i = 0; i < n; i++){
            for(int j = i + 1; j < n; j++){
                double w = rows.get(i).parseWeight(j);
                if(w < 0) w = 0;
                m[i][j] = w;
                m[j][i] = w;
            }
        }

        graph.rebuildGraph(m, INITIAL_PHEROMONE);
        refreshTableFromGraph();
        drawScene();
        statusLabel.setText("Матрица применена. Вершин: " + graph.size()
                + ", рёбер: " + graph.getEdges().size() / 2);
    }

    private void onResetMatrix(){
        buildDefaultGraph();
        Platform.runLater(() ->{
            layoutNodesOnCircle();
            rebuildTable();
            drawScene();
        });
    }

    private void onRandomMatrix(){
        buildRandomGraph();
        Platform.runLater(() ->{
            layoutNodesOnCircle();
            rebuildTable();
            drawScene();
        });
    }

    private void drawScene() {
        var gc = graphCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, graphCanvas.getWidth(), graphCanvas.getHeight());

        double maxP = 0.0, maxW = 0.0;
        for (Edge e : graph.getEdges()) {
            maxP = Math.max(maxP, e.getPheromone());
            maxW = Math.max(maxW, e.getWeight());
        }
        if (maxP <= 0) maxP = 1e-9;
        if (maxW <= 0) maxW = 1e-9;

        for (Edge e : graph.getEdges()) {
            double w = e.getWeight();
            double p = e.getPheromone();

            gc.setStroke(Color.GREEN.interpolate(Color.RED, p / maxP));

            double linew = (1.0 - w / maxW) * 10.0;
            gc.setLineWidth(Math.max(1.0, linew));

            gc.strokeLine(e.getFrom().getX(), e.getFrom().getY(),
                    e.getTo().getX(),   e.getTo().getY());
        }

        java.util.List<java.util.List<java.util.List<Integer>>> history =
                (aa == null) ? null : aa.getHistory();
        if (history != null && !history.isEmpty()
                && currentFrame >= 0 && currentFrame < history.size()) {

            java.util.List<java.util.List<Integer>> routes = history.get(currentFrame);
            Color[] palette = {
                    Color.web("#1E88E5", 0.85),
                    Color.web("#43A047", 0.85),
                    Color.web("#FB8C00", 0.85),
                    Color.web("#8E24AA", 0.85),
                    Color.web("#00ACC1", 0.85),
                    Color.web("#D81B60", 0.85),
                    Color.web("#6D4C41", 0.85)
            };

            gc.setLineWidth(2.0);
            for (int a = 0; a < routes.size(); a++) {
                java.util.List<Integer> route = routes.get(a);
                if (route == null || route.size() < 2) continue;
                gc.setStroke(palette[a % palette.length]);

                for (int i = 0; i < route.size() - 1; i++) {
                    Node n1 = graph.getNodes().get(route.get(i));
                    Node n2 = graph.getNodes().get(route.get(i + 1));
                    gc.strokeLine(n1.getX(), n1.getY(), n2.getX(), n2.getY());
                }
                Node nf = graph.getNodes().get(route.get(0));
                Node nl = graph.getNodes().get(route.get(route.size() - 1));
                gc.strokeLine(nl.getX(), nl.getY(), nf.getX(), nf.getY());
            }
        }

        for (Node nd : graph.getNodes()) {
            double r = 12;
            gc.setFill(Color.DARKBLUE);
            gc.fillOval(nd.getX() - r, nd.getY() - r, 2 * r, 2 * r);
            gc.setFill(Color.WHITE);
            gc.fillText(String.valueOf(nd.getId() + 1), nd.getX() - 4, nd.getY() + 4);
        }
    }

    private void onAddNode(){
        graph.addNodeAt(0, 0);

        int n = graph.size();
        double[][] m = new double[n][n];
        for(Edge e : graph.getEdges()){
            int i = e.getFrom().getId();
            int j = e.getTo().getId();
            if(i < n && j < n) m[i][j] = e.getWeight();
        }

        for(int j = 0; j < n - 1; j++){
            m[n - 1][j] = DEFAULT_EDGE_LENGTH;
            m[j][n - 1] = DEFAULT_EDGE_LENGTH;
        }

        graph.rebuildGraph(m, INITIAL_PHEROMONE);
        layoutNodesOnCircle();
        rebuildTable();
        drawScene();
        statusLabel.setText("Вершин: " + graph.size());
    }

    private void onRemoveNode(){
        int idx = adjacencyTable.getSelectionModel().getSelectedIndex();
        if(idx < 0){
            statusLabel.setText("Выберите строку в таблице для удаления.");
            return;
        }
        if(graph.size() <= MIN_NODES){
            statusLabel.setText("Нельзя удалить: минимум " + MIN_NODES + " вершины.");
            return;
        }

        int n = graph.size();

        double[][] m = new double[n][n];
        for(Edge e : graph.getEdges()){
            int i = e.getFrom().getId();
            int j = e.getTo().getId();
            if(i < n && j < n) m[i][j] = e.getWeight();
        }

        int k = n - 1;
        double[][] nm = new double[k][k];
        for(int i = 0, ii = 0; i < n; i++){
            if(i == idx) continue;
            for(int j = 0, jj = 0; j < n; j++){
                if(j == idx) continue;
                nm[ii][jj++] = m[i][j];
            }
            ii++;
        }

        graph.getNodes().remove(idx);
        for(int i = 0; i < graph.getNodes().size(); i++){
            Node old = graph.getNodes().get(i);
            graph.getNodes().set(i, new Node(i, old.getX(), old.getY()));
        }

        graph.rebuildGraph(nm, INITIAL_PHEROMONE);
        layoutNodesOnCircle();
        rebuildTable();
        drawScene();
        statusLabel.setText("Вершин: " + graph.size());
    }
}
