# Multiplayer Bingo Game (Java)

## Overview

The **Multiplayer Bingo Game** is a network-based desktop application developed in Java. The project allows multiple players to connect to a central server and play Bingo in real time using an interactive graphical interface.

The application uses **JavaFX** for GUI development and **Socket Programming** for real-time multiplayer communication. The project demonstrates concepts of Object-Oriented Programming (OOP), networking, multithreading, event handling, and modular programming.

---

# Features

* Multiplayer real-time Bingo gameplay
* Interactive JavaFX GUI
* Client-server architecture using sockets
* Live chat system between players
* Random Bingo number generation
* Automatic Bingo validation
* Real-time scoreboard updates
* Peek feature with point deduction
* Winner announcement popup
* Light and Dark theme support
* Sound effects for gameplay events

---

# Technologies Used

* Java (JDK 17+)
* JavaFX
* Socket Programming
* Multithreading
* Object-Oriented Programming (OOP)

---

# Project Structure

```text
src/
│
├── BingoApp.java
├── BingoClient.java
├── BingoServer.java
├── ClientHandler.java
├── BingoBoard.java
├── BingoNumberGenerator.java
├── PlayerInfo.java
└── PlayerScore.java
```

### Class Description

| Class Name             | Purpose                                 |
| ---------------------- | --------------------------------------- |
| `BingoApp`             | Handles GUI and client-side logic       |
| `BingoClient`          | Manages client-server communication     |
| `BingoServer`          | Controls game logic and synchronization |
| `ClientHandler`        | Handles individual client connections   |
| `BingoBoard`           | Generates and manages Bingo boards      |
| `BingoNumberGenerator` | Generates random non-repeating numbers  |
| `PlayerInfo`           | Stores player information               |
| `PlayerScore`          | Manages scoring system                  |

---

# System Requirements

## Software Requirements

* Java Development Kit (JDK 17 or higher)
* JavaFX SDK
* IntelliJ IDEA / Eclipse / NetBeans / VS Code

## Hardware Requirements

* Minimum 4 GB RAM
* Stable internet/network connection

---

# How to Run the Project

## Step 1: Start the Server

Run the `BingoServer.java` file.

The server will start listening for client connections on port `5000`.

---

## Step 2: Start the Client

Run the `BingoApp.java` file.

Enter your player name and click **Join Game**.

---

## Step 3: Play the Game

* A 5×5 Bingo board will be generated automatically.
* The center cell is marked as **FREE**.
* The server continuously calls random numbers.
* Matching numbers can be marked on the board.
* Players can:

  * Chat with others
  * Use the Peek feature
  * Claim Bingo

---

# Game Rules

* Completing a row, column, or diagonal allows a player to claim Bingo.
* The server verifies all Bingo claims.
* One free peek is allowed.
* Additional peeks deduct 10 points.
* The game ends when a player completes the full board.
* The player with the highest score wins.

---

# Core Concepts Implemented

## Socket Programming

Used for real-time communication between clients and the server.

## Multithreading

Each client is handled using separate threads for smooth gameplay.

## Networking

Implements a centralized client-server architecture for synchronized multiplayer gaming.

## GUI Development

JavaFX is used to create an interactive and responsive user interface.

---

# GUI Components

* JavaFX `Scene` and `Stage`
* `VBox`, `HBox`, and `GridPane`
* `ToggleButtons` for Bingo cells
* `TextField` for player input
* `ListView` and `TextArea` for chat and logs

---

# Event Handling

* Button actions using `setOnAction()`
* Thread-safe UI updates using `Platform.runLater()`
* Real-time server message processing

---

# Learning Outcomes

This project helped in understanding:

* Java GUI development
* Socket programming
* Multithreading
* Event-driven programming
* Client-server architecture
* Modular software design

---

# Conclusion

The Multiplayer Bingo Game is a complete Java-based semester project that successfully demonstrates networking, GUI development, OOP concepts, and real-time multiplayer interaction. The project is interactive, scalable, and suitable for academic evaluation and demonstrations.
