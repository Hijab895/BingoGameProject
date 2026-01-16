
package com.bingo.app;

import java.io.*;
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

    public void connect() {
        new Thread(() -> {
            try {
                socket = new Socket(serverIP, serverPort);
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

                // send player name as first line
                out.println(playerName);

                messageCallback.accept("Connected to server!");

                String message;
                while ((message = in.readLine()) != null) {
                    messageCallback.accept(message);
                }

            } catch (IOException e) {
                messageCallback.accept("Error: " + e.getMessage());
            }
        }).start();
    }

    public void sendMessage(String msg) {
        if (out != null) out.println(msg);
    }

    public void close() {
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
    }
}
