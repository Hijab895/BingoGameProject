package com.bingo.app;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class BingoServer {

    private int port = 5000;
    private ServerSocket serverSocket;
    private List<ClientHandler> clients = Collections.synchronizedList(new ArrayList<>());
    private BingoNumberGenerator generator = new BingoNumberGenerator();
    private volatile boolean gameOver = false;

    public BingoServer() {
        startServer();
    }

    private void startServer() {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("Server started on port " + port);

            // accept clients in a separate thread pool
            ExecutorService pool = Executors.newCachedThreadPool();
            new Thread(() -> acceptClients(pool)).start();

            // call numbers periodically (separate thread)
            callNumbersLoop();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void acceptClients(ExecutorService pool) {
        while (!serverSocket.isClosed()) {
            try {
                Socket socket = serverSocket.accept();
                ClientHandler clientHandler = new ClientHandler(socket);
                clients.add(clientHandler);
                pool.submit(clientHandler);
                System.out.println("New client connected: " + socket.getInetAddress());
            } catch (IOException e) {
                if (!serverSocket.isClosed()) e.printStackTrace();
            }
        }
    }

    // Calls a new number every 5 seconds until exhausted or gameOver
    private void callNumbersLoop() {
        new Thread(() -> {
            while (!gameOver && generator.hasNext()) {
                try {
                    Thread.sleep(5000); // wait between calls
                    if (gameOver) break;
                    int number = generator.getNextNumber();
                    broadcast("NUMBER:" + number);
                    System.out.println("Number called: " + number);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                    Thread.currentThread().interrupt();
                }
            }
            if (!gameOver) {
                broadcast("CHAT:No more numbers. Game ended.");
                System.out.println("No more numbers to call.");
            }
        }).start();
    }

    // Thread-safe broadcast to all clients
    private void broadcast(String message) {
        synchronized (clients) {
            Iterator<ClientHandler> it = clients.iterator();
            while (it.hasNext()) {
                ClientHandler client = it.next();
                try {
                    client.sendMessage(message);
                } catch (Exception ex) {
                    // If sending fails, remove that client
                    it.remove();
                }
            }
        }
    }

    // Called when a client claims Bingo
    private synchronized void verifyBingo(String playerName) {
        if (gameOver) return; // already have a winner
        gameOver = true;
        String announcement = "BINGO:" + playerName + " wins!";
        System.out.println("Bingo claimed by: " + playerName);
        broadcast(announcement);
    }

    // Inner class to handle each client connection
    private class ClientHandler implements Runnable {

        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String playerName;

        public ClientHandler(Socket socket) {
            this.socket = socket;
            try {
                out = new PrintWriter(socket.getOutputStream(), true);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out.println("Welcome to Bingo! Please enter your name:");
                playerName = in.readLine();
                if (playerName == null || playerName.trim().isEmpty()) playerName = "Player";
                broadcast("CHAT:" + playerName + " has joined the game.");
            } catch (IOException e) {
                e.printStackTrace();
                closeQuietly();
            }
        }

        public void sendMessage(String message) {
            out.println(message);
        }

        @Override
        public void run() {
            try {
                String msg;
                while (!gameOver && (msg = in.readLine()) != null) {
                    if (msg.trim().isEmpty()) continue;

                    // If player claims Bingo
                    if (msg.equalsIgnoreCase("BINGO") || msg.startsWith("BINGO")) {
                        // Let server verify and announce the first claimant
                        verifyBingo(playerName);
                    } else {
                        // Normal chat message
                        broadcast("CHAT:" + playerName + ": " + msg);
                    }
                }
            } catch (IOException e) {
                // client disconnected unexpectedly
            } finally {
                closeQuietly();
                clients.remove(this);
                broadcast("CHAT:" + playerName + " has left the game.");
            }
        }

        private void closeQuietly() {
            try {
                if (socket != null && !socket.isClosed()) socket.close();
            } catch (IOException ignored) {}
        }
    }

    // Main method to start the server
    public static void main(String[] args) {
        new BingoServer();
    }
}
