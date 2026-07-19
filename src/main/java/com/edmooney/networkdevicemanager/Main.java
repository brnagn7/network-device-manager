package com.edmooney.networkdevicemanager;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import com.edmooney.networkdevicemanager.database.DatabaseManager;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        DatabaseManager.initializeDatabase();

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/Main.fxml")
        );
        Scene scene = new Scene(loader.load());
        primaryStage.setTitle("Network Device Manager");
        primaryStage.setMinWidth(850);
        primaryStage.setMinHeight(450);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
