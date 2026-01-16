package com.bingo.app;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.scene.media.AudioClip;
import javafx.util.Duration;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class BingoApp extends Application {

    private BingoClient client;

    // UI pieces
    private VBox chatMessages;
    private TextArea systemLog;
    private ListView<PlayerInfo> scoreboard;

    private GridPane boardGrid;
    private BingoBoard bingoBoard;
    private Map<Integer, ToggleButton> cellButtons = new HashMap<>();

    private TextField nameField;
    private Button joinBtn;
    private Button claimBtn;
    private Button peekBtn;
    private TextField chatInput;
    private Button sendBtn;

    private String myName = "";

    // sounds
    private AudioClip callSound, claimSound, winSound;

    // theme
    private boolean darkMode = false;

    // chat duplicate prevention
    private String lastChat = "";
    // Thread-safe local scoreboard map
    private final Map<String, PlayerInfo> localScores = new ConcurrentHashMap<>();


    @Override
    public void start(Stage stage) {
        loadSounds();
        Platform.runLater(() -> {
            if (callSound != null) callSound.play();
        });

        // Top bar (name + join + theme toggle)
        nameField = new TextField();
        nameField.setPromptText("Enter name");
        nameField.setPrefWidth(180);
        joinBtn = new Button("Join Game");
        joinBtn.setOnAction(e -> joinGame());
        Button themeBtn = new Button("Toggle Theme");
        themeBtn.setOnAction(e -> toggleTheme());
        HBox topBar = new HBox(8, new Label("Name:"), nameField, joinBtn, themeBtn);
        topBar.setPadding(new Insets(8));
        topBar.setAlignment(Pos.CENTER_LEFT);

        // Center: board
        boardGrid = new GridPane();
        boardGrid.setHgap(8);
        boardGrid.setVgap(8);
        boardGrid.setPadding(new Insets(10));
        boardGrid.setDisable(true);

        VBox boardContainer = new VBox(10);
        Label boardTitle = new Label("Bingo Board");
        boardTitle.setFont(Font.font(16));
        boardContainer.getChildren().addAll(boardTitle, boardGrid);
        boardContainer.setPadding(new Insets(8));
        boardContainer.setAlignment(Pos.TOP_CENTER);

        // Left: Chat panel
        chatMessages = new VBox(8);
        chatMessages.setPadding(new Insets(8));
        ScrollPane chatScroll = new ScrollPane(chatMessages);
        chatScroll.setFitToWidth(true);
        chatScroll.setPrefSize(320, 420);

        chatInput = new TextField();
        chatInput.setPromptText("Type message and press Enter");
        chatInput.setPrefWidth(240);
        chatInput.setOnAction(e -> sendChat());
        sendBtn = new Button("Send");
        sendBtn.setOnAction(e -> sendChat());
        HBox chatBox = new HBox(6, chatInput, sendBtn);
        chatBox.setPadding(new Insets(6));

        VBox chatPane = new VBox(6, new Label("Chat"), chatScroll, chatBox);
        chatPane.setPrefWidth(340);
        chatPane.setPadding(new Insets(6));

        // Right: System log + Scoreboard
        systemLog = new TextArea();
        systemLog.setEditable(false);
        systemLog.setPrefSize(300, 240);

        scoreboard = new ListView<>();
        scoreboard.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(PlayerInfo p, boolean empty) {
                super.updateItem(p, empty);
                if (empty || p == null) { setGraphic(null); setText(null); return; }
                HBox row = new HBox(8);
                row.setAlignment(Pos.CENTER_LEFT);
                Circle color = new Circle(8, p.getColor());
                Label name = new Label(p.getName());
                name.setFont(Font.font(13));
                Label pts = new Label(p.getPoints() + " pts"); pts.setStyle("-fx-font-weight:bold");
                Label trophies = new Label("🏆 " + p.getTrophies());
                Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
                row.getChildren().addAll(color, name, spacer, pts, trophies);
                setGraphic(row);
            }
        });
        scoreboard.setPrefSize(300, 160);

        VBox rightPane = new VBox(8, new Label("System Log"), systemLog, new Label("Scoreboard"), scoreboard);
        rightPane.setPadding(new Insets(6));
        rightPane.setPrefWidth(320);

        // Bottom actions (Peek & Claim)
        peekBtn = new Button("Peek (10 pts)");
        peekBtn.setDisable(true);
        peekBtn.setOnAction(e -> requestPeek());
        claimBtn = new Button("Claim BINGO");
        claimBtn.setDisable(true);
        claimBtn.setOnAction(e -> claimBingo());
        HBox actions = new HBox(10, peekBtn, claimBtn);
        actions.setPadding(new Insets(8));
        actions.setAlignment(Pos.CENTER);

        // Layout: 3-column HBox
        HBox main = new HBox(12, chatPane, boardContainer, rightPane);
        main.setPadding(new Insets(6));

        VBox root = new VBox(6, topBar, main, actions);
        Scene scene = new Scene(root, 1150, 700);

        stage.setScene(scene);
        stage.setTitle("Bingo Game Client - 3-Panel");
        stage.show();
    }

    private void loadSounds() {
        callSound = loadAudioClip("/sounds/call.wav", "CALL");
        claimSound = loadAudioClip("/sounds/claim.wav", "CLAIM");
        winSound = loadAudioClip("/sounds/win.wav", "WIN");
    }

    private AudioClip loadAudioClip(String resourcePath, String name) {
        try {
            var url = getClass().getResource(resourcePath);
            if (url == null) {
                System.out.println("Sound file not found: " + resourcePath);
                return null;
            }
            AudioClip clip = new AudioClip(url.toExternalForm());
            System.out.println(name + " sound loaded: " + url);
            return clip;
        } catch (Exception ex) {
            System.out.println("Failed to load sound " + name + ": " + ex.getMessage());
            return null;
        }
    }

    private void joinGame() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) { showAlert("Enter name"); return; }
        myName = name;

        bingoBoard = new BingoBoard();
        buildBoardUI();

        client = new BingoClient("localhost", 5000, myName, this::onServerMessage);
        appendSystem("Connecting to server...");
        client.connect();

        nameField.setDisable(true); nameField.setVisible(false);
        joinBtn.setDisable(true);
        peekBtn.setDisable(false);
        claimBtn.setDisable(false);
        boardGrid.setDisable(false);
    }

    private void buildBoardUI() {
        boardGrid.getChildren().clear();
        cellButtons.clear();
        int[][] b = bingoBoard.getBoard();
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                int num = b[r][c];
                String label = (num == 0) ? "FREE" : String.valueOf(num);
                ToggleButton btn = new ToggleButton(label);
                btn.setMinSize(80, 60);

                if (num == 0) {
                    btn.setDisable(true);
                    btn.setSelected(true);
                    btn.setStyle("-fx-background-color: lightblue; -fx-font-weight: bold");
                } else {
                    btn.setOnAction(e -> {
                        if (btn.isSelected()) {
                            bingoBoard.markNumber(num);
                            btn.setStyle("-fx-background-color: lightgreen");
                        }
                    });
                }
                cellButtons.put(num, btn);
                boardGrid.add(btn, c, r);
            }
        }
    }

    private void onServerMessage(String raw) {
        Platform.runLater(() -> {
            if (raw == null) return;
    if (raw.startsWith("NUMBER:")) {
    int n = Integer.parseInt(raw.split(":")[1].trim());
    appendSystem("Number called: " + n);
    if (callSound != null) callSound.play();

    ToggleButton tb = cellButtons.get(n);
    if (tb != null) {
        tb.setSelected(true);
        tb.setStyle("-fx-background-color: yellow");
    }
    bingoBoard.markNumber(n);
}



            else if (raw.startsWith("PEEK:")) {
    Platform.runLater(() -> {   // ensure UI thread
        try {
            int n = Integer.parseInt(raw.split(":")[1].trim());
            ToggleButton tb = cellButtons.get(n);
            if (tb != null) {
                tb.setSelected(true);
                tb.setStyle("-fx-background-color: orange");
                bingoBoard.markNumber(n);
            }
        }
         catch (Exception ex) {
            appendSystem("Error parsing PEEK: " + raw + " - " + ex.getMessage());
        }
    });
}



            else if (raw.startsWith("SCOREBOARD:")) {
                updateScoreboardFromServer(raw.substring("SCOREBOARD:".length()));
            }

            else if (raw.startsWith("BINGO:")) {
                    appendSystem(raw);
                    if (winSound != null) winSound.play();
                        playWinningAnimation();  // <-- call it here
}


            else if (raw.startsWith("CHAT:")) {
                String rest = raw.substring(5);
                String[] parts = rest.split(":", 2);
                String who = parts.length > 0 ? parts[0].trim() : "Server";
                String msg = parts.length > 1 ? parts[1].trim() : "";
                boolean local = who.equalsIgnoreCase(myName);
                addChatBubble(who, msg, local);
            }
            else if (raw.startsWith("GAME_OVER:")) {
    String data = raw.substring("GAME_OVER:".length());
    String[] p = data.split("\\|");
    String winner = p[0];
    String pts = p[1];

    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle("Game Over");
    alert.setHeaderText("🏆 Winner Announced!");
    alert.setContentText(winner + " won the game with " + pts + " points!");
    alert.showAndWait();

    appendSystem("GAME OVER! Winner: " + winner + " (" + pts + " pts)");
}

        });
    }

    private void addChatBubble(String sender, String text, boolean isLocal) {
        if ((sender + text).equals(lastChat)) return;
        lastChat = sender + text;

        HBox row = new HBox();
        row.setPadding(new Insets(4));
        Label bubble = new Label(text + "\n" + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        bubble.setWrapText(true);
        bubble.setMaxWidth(260);
        bubble.setPadding(new Insets(8));
        bubble.setStyle(isLocal
                ? "-fx-background-color:#DCF8C6; -fx-background-radius:10; -fx-text-fill:#000000"
                : "-fx-background-color:#FFFFFF; -fx-background-radius:10; -fx-text-fill:#000000");
        if (isLocal) row.setAlignment(Pos.CENTER_RIGHT);
        else row.setAlignment(Pos.CENTER_LEFT);
        row.getChildren().add(bubble);
        chatMessages.getChildren().add(row);
        Platform.runLater(() -> ((ScrollPane) chatMessages.getParent()).setVvalue(1.0));
    }

    private void appendSystem(String txt) {
        systemLog.appendText(txt + "\n");
    }

    private void sendChat() {
        String t = chatInput.getText().trim();
        if (t.isEmpty() || client == null) return;
        client.sendMessage(t);
        chatInput.clear();
    }

private void requestPeek() {
    if (client == null) return;

    Alert confirm = new Alert(
        Alert.AlertType.CONFIRMATION,
        "Request PEEK?",
        ButtonType.YES,
        ButtonType.NO
    );

    confirm.showAndWait().ifPresent(b -> {
        if (b == ButtonType.YES) {
            client.sendMessage("PEEK"); // ✅ server decides everything
        }
    });
}



    private void claimBingo() {
        if (bingoBoard == null) return;
        if (bingoBoard.hasBingo()) {
            appendSystem("You claim BINGO! Sending to server...");
            client.sendMessage("BINGO");
            if (claimSound != null) claimSound.play();
        } else {
            appendSystem("You do NOT have Bingo yet.");
            Alert a = new Alert(Alert.AlertType.INFORMATION, "You don't have BINGO yet.", ButtonType.OK); a.showAndWait();
        }
    }

    private void updateScoreboardFromServer(String payload) {
    // Clear previous local scores
    localScores.clear();

    for (String entry : payload.split(";")) {
        if (entry.isBlank()) continue;
        try {
            String[] f = entry.split("\\|", 4);
            String name = f[0];
            int pts = Integer.parseInt(f[1]);
            int troph = Integer.parseInt(f[2]);
            String hex = f.length > 3 ? f[3] : "#cccccc";
            Color col = Color.web(hex);

            PlayerInfo p = new PlayerInfo(name, pts, troph, col);
            localScores.put(name, p);
        } catch (Exception ex) {
            // ignore parse errors
        }
    }

    // Sort by points descending and update the ListView
    List<PlayerInfo> sortedList = new ArrayList<>(localScores.values());
    sortedList.sort(Comparator.comparingInt(PlayerInfo::getPoints).reversed());
    scoreboard.getItems().setAll(sortedList);
}


    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK); a.showAndWait();
    }

    private void toggleTheme() {
        darkMode = !darkMode;
        if (darkMode) {
            boardGrid.getScene().getRoot().setStyle("-fx-background-color: #2b2b2b; -fx-text-fill: #e0e0e0;");
        } else {
            boardGrid.getScene().getRoot().setStyle("");
        }
    }

    private void playWinningAnimation() {
        Timeline timeline = new Timeline(
            new KeyFrame(Duration.seconds(0.0), e -> cellButtons.values().forEach(btn -> {
                if (btn.isSelected()) btn.setStyle("-fx-background-color: gold");
            })),
            new KeyFrame(Duration.seconds(0.5), e -> cellButtons.values().forEach(btn -> {
                if (btn.isSelected()) btn.setStyle("-fx-background-color: yellow");
            }))
        );
        timeline.setCycleCount(6);
        timeline.play();
    }

    @Override
    public void stop() throws Exception {
        if (client != null) client.close();
        super.stop();
    }

    public static void main(String[] args) { launch(args); }
}


