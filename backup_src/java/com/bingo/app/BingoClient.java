package com.bingo.app;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.function.Consumer;

public class BingoClient {

    private final String serverIP;
    private final int serverPort;
    private final String playerName;

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    private final Consumer<String> messageCallback;

    public BingoClient(String serverIP, int serverPort, String playerName, Consumer<String> messageCallback) {
        this.serverIP = serverIP;
        this.serverPort = serverPort;
        this.playerName = playerName;
        this.messageCallback = messageCallback;
    }

    // Connects to the server
    public void connect() {
        new Thread(() -> {
            try {
                socket = new Socket(serverIP, serverPort);
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                // Send player name
                out.println(playerName);

                messageCallback.accept("Connected to server!");

                // Listen for incoming messages
                String message;
                while ((message = in.readLine()) != null) {
                    messageCallback.accept(message);
                }

            } catch (IOException e) {
                messageCallback.accept("Error: " + e.getMessage());
            }
        }).start();
    }

    // Send message to server
    public void sendMessage(String msg) {
        if (out != null) {
            out.println(msg);
        }
    }

    // Close client
    public void close() {
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {}
    }
}
