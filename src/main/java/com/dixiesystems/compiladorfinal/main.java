package com.dixiesystems.compiladorfinal;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

//Clase principal de la aplicación JavaFX.
//Carga el FXML con el menú de temas.

public class main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("compiler-view.fxml"));

        // Un poco más pequeña que antes
        Scene scene = new Scene(root, 1000, 650);

        primaryStage.setTitle("Compilador - Lenguajes y Autómatas");
        primaryStage.setScene(scene);

        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(550);

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
