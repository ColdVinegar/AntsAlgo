module com.example.antsalgo {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.antsalgo to javafx.fxml;
    exports com.example.antsalgo;
}