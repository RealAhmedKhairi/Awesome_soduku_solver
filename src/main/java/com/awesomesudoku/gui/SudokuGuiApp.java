package com.awesomesudoku.gui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SudokuGuiApp extends Application {

    @Override
    public void start(Stage stage) {
        SolverPageView sequentialPage = new SolverPageView(false);
        SolverPageView parallelPage = new SolverPageView(true);

        BorderPane root = new BorderPane();

        Button seqBtn = new Button("Sequential Page");
        Button parBtn = new Button("Parallel Page");

        seqBtn.setOnAction(e -> {
            root.setCenter(sequentialPage);
            seqBtn.setDisable(true);
            parBtn.setDisable(false);
        });

        parBtn.setOnAction(e -> {
            root.setCenter(parallelPage);
            parBtn.setDisable(true);
            seqBtn.setDisable(false);
        });

        HBox navBar = new HBox(10, new Label("Mode:"), seqBtn, parBtn);
        navBar.setAlignment(Pos.CENTER);
        navBar.setPadding(new Insets(12));

        root.setTop(new VBox(navBar, new Separator()));

        // Start directly on the Sequential page
        root.setCenter(sequentialPage);
        seqBtn.setDisable(true);

        Scene scene = new Scene(root, 520, 560);
        stage.setTitle("Sudoku Solver");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
