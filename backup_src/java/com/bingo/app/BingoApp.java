package com.bingo.app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class BingoApp extends Application {

    private BingoClient client;
    private TextArea messages;

    @Override
    public void start(Stage stage) {

        messages = new TextArea();
        messages.setEditable(false);

        Button connectBtn = new Button("Connect to Server");

        connectBtn.setOnAction(e -> connectToServer());

        VBox root = new VBox(10, connectBtn, messages);

        Scene scene = new Scene(root, 400, 400);
        stage.setTitle("Bingo Game Client");
        stage.setScene(scene);
        stage.show();
    }

    private void connectToServer() {
        client = new BingoClient(
                "127.0.0.1",         // server IP
                5000,                // server port
                "Player1",           // name
                msg -> messages.appendText(msg + "\n")
        );

        messages.appendText("Connecting...\n");
        client.connect();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

