package com.example.antsalgo;

import javafx.beans.property.SimpleStringProperty;

public class TableControl {
    private final SimpleStringProperty[] cells;

    public TableControl(int columns) {
        cells = new SimpleStringProperty[columns];
        for (int i = 0; i < columns; i++) cells[i] = new SimpleStringProperty("0");
    }

    public SimpleStringProperty cellProperty(int col) { return cells[col]; }
    public String getCell(int col) { return cells[col].get(); }
    public void setCell(int col, String v) { cells[col].set(v); }

    public double parseWeight(int col) {
        try {
            String s = cells[col].get() == null ? "" : cells[col].get().trim();
            if (s.isEmpty()) return 0.0;
            return Double.parseDouble(s.replace(',', '.'));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
