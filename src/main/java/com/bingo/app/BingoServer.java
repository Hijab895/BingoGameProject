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
    private volatile Thread callerThread;

    // scoring + rounds
    private final Map<String, PlayerScore> scores = new ConcurrentHashMap<>();
    private int round = 1;
    private final Map<String, BingoBoard> playerBoards = new ConcurrentHashMap<>();


    public BingoServer() {
        startServer();
    }

    private void startServer() {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("Server started on port " + port);

            ExecutorService pool = Executors.newCachedThreadPool();
            new Thread(() -> acceptClients(pool)).start();
            callNumbersLoop();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void acceptClients(ExecutorService pool) {
        while (!serverSocket.isClosed()) {
            try {
                Socket socket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(socket);
                clients.add(handler);
                pool.submit(handler);
            } catch (IOException e) {
                if (!serverSocket.isClosed()) e.printStackTrace();
            }
        }
    }

    private void callNumbersLoop() {
        callerThread = new Thread(() -> {
            while (!gameOver && generator.hasNext()) {
                try {
                    Thread.sleep(5000);
                    if (gameOver) break;
                    int number = generator.getNextNumber();


                    // MARK NUMBER ON ALL PLAYERS' BOARDS

                    for (BingoBoard board : playerBoards.values()) {
    
                        board.markNumber(number);
}

broadcast("NUMBER:" + number);
System.out.println("Number called: " + number);

                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        callerThread.start();
    }

    private void broadcast(String msg) {
        synchronized (clients) {
            Iterator<ClientHandler> it = clients.iterator();
            while (it.hasNext()) {
                ClientHandler c = it.next();
                try {
                    c.sendMessage(msg);
                } catch (Exception ex) {
                    it.remove();
                }
            }
        }
    }

   private synchronized void verifyBingo(String player) {
    if (gameOver) return;

    BingoBoard board = playerBoards.get(player);
    if (board == null) {
        broadcast("CHAT:Server: Invalid Bingo claim by " + player);
        return;
    }

    // Count NEW bingo lines for this round
    int newLines = board.countNewBingos();
    if (newLines <= 0) {
        broadcast("CHAT:Server: Invalid Bingo claim by " + player + " (no new lines completed)");
        return;
    }

    // Award points and trophies based on new lines only
    PlayerScore ps = scores.get(player);
    if (ps != null) {
        ps.points += 50 * newLines;  // 50 points per new line
        ps.trophies += newLines;     // trophies increment per new line
    }

    broadcast("BINGO:" + player + " completed " + newLines + " line(s) in Round " + round);
    sendScoreboard();

    // Stop current number calling thread temporarily
    if (callerThread != null) callerThread.interrupt();

    // Check for full board completion (optional game end)
    if (board.isFullBoardCompleted()) {
        endGameByPoints();   // highest points wins
        return;
    }

    // Start next round after short delay
    new Thread(() -> {
        try { Thread.sleep(4000); } catch (InterruptedException ignored) {}
        startNewRound();
    }).start();
}




    private synchronized void startNewRound() {
    round++;
    gameOver = false;
    generator = new BingoNumberGenerator();

    // Reset FREE PEEK only, keep claimed lines
    //scores.values().forEach(ps -> ps.freePeekUsed = false);

    broadcast("CHAT:Server: Starting Round " + round);
    sendScoreboard();
    callNumbersLoop();
}


    private synchronized void endGameByPoints() {
    if (gameOver) return;
    gameOver = true;

    if (callerThread != null) callerThread.interrupt();

    String winner = null;
    int maxPoints = Integer.MIN_VALUE;

    for (Map.Entry<String, PlayerScore> e : scores.entrySet()) {
        if (e.getValue().points > maxPoints) {
            maxPoints = e.getValue().points;
            winner = e.getKey();
        }
    }

    if (winner != null) {
        broadcast("GAME_OVER:" + winner + "|" + maxPoints);
        broadcast("CHAT:Server: Game finished! Winner is " + winner);
    }
}


    private void sendScoreboard() {
        StringBuilder sb = new StringBuilder("SCOREBOARD:");
        scores.forEach((name, ps) -> {
            sb.append(name).append("|")
              .append(ps.points).append("|")
              .append(ps.trophies).append("|")
              .append(ps.color).append(";");
        });
        broadcast(sb.toString());
    }

    private String randomColor() {
        String[] colors = {
            "#e57373", "#64b5f6", "#81c784",
            "#ffd54f", "#ba68c8", "#4db6ac"
        };
        return colors[new Random().nextInt(colors.length)];
    }
// classes

    private static class PlayerScore {
        int points = 0;
        int trophies = 0;
        boolean freePeekUsed = false;
        String color;

        PlayerScore(String color) {
            this.color = color;
        }
    }

    private class ClientHandler implements Runnable {
        private Socket socket;
        private PrintWriter out;
        private BufferedReader in;
        private String playerName;

        ClientHandler(Socket socket) {
    this.socket = socket;
    try {
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

        // 1. Read player name
        playerName = in.readLine();
        if (playerName == null || playerName.isBlank()) {
            playerName = "Player";
        }

        // 2. Create a new server-side BingoBoard for this player
        playerBoards.putIfAbsent(playerName, new BingoBoard());

        // 3. Initialize player score
        scores.putIfAbsent(playerName, new PlayerScore(randomColor()));

        // 4. Send updated scoreboard to all players
        sendScoreboard();

        // 5. Notify chat that player joined
        broadcast("CHAT:" + playerName + ": joined the game");
    } catch (IOException e) {
        close();
    }
}


        void sendMessage(String msg) {
            out.println(msg);
        }

        @Override
        public void run() {
            try {
                String msg;
                while ((msg = in.readLine()) != null) {

                    if (msg.equalsIgnoreCase("BINGO")) {
                        verifyBingo(playerName);
                    }

                    // --- UPDATED PEEK HANDLING ---
                    else if (msg.equalsIgnoreCase("PEEK")) {
    PlayerScore ps = scores.get(playerName);
    BingoBoard board = playerBoards.get(playerName);
    if (ps == null || board == null) continue;

    List<Integer> remainingNumbers = board.getUnmarkedNumbers();
    if (remainingNumbers.isEmpty()) {
        out.println("CHAT:Server: No numbers left to peek!");
        continue;
    }

    int numberToReveal = -1;

    if (!ps.freePeekUsed) {
        ps.freePeekUsed = true;
        out.println("CHAT:Server: You used your FREE PEEK!");
        numberToReveal = remainingNumbers.get(new Random().nextInt(remainingNumbers.size()));
        board.markNumber(numberToReveal); // mark server-side board
        out.println("PEEK:" + numberToReveal); // send only to this player
    }
    else if (ps.points >= 10) {
        ps.points -= 10;
        out.println("CHAT:Server: You used a PEEK (-10 pts)");
        numberToReveal = remainingNumbers.get(new Random().nextInt(remainingNumbers.size()));
        board.markNumber(numberToReveal);
        out.println("PEEK:" + numberToReveal);
    }
    else {
        out.println("CHAT:Server: Not enough points for PEEK");
        continue;
    }

    sendScoreboard(); // update points for all
}




                    else {
                        broadcast("CHAT:" + playerName + ":" + msg);
                    }
                }
            } catch (IOException ignored) {
            } finally {
                close();
            }
        }

        private void close() {
            try { socket.close(); } catch (IOException ignored) {}
            clients.remove(this);
        }
    }

    public static void main(String[] args) {
        new BingoServer();
    }
}
