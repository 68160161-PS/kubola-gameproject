package com.dummygame.model;

/**
 * Class: GameSettings (การตั้งค่าเกม)
 * หลักการ OOP: Encapsulation (Singleton Pattern)
 * เก็บการตั้งค่าต่างๆ ของเกม
 */
public class GameSettings {

    // Singleton instance
    private static GameSettings instance;

    // Encapsulation: private fields
    private int numberOfPlayers;
    private int cardsPerPlayer;
    private ComputerPlayer.Difficulty aiDifficulty;
    private boolean soundEnabled;
    private boolean animationEnabled;
    private String playerName;
    private int maxRounds;
    private boolean showAICards;   // debug mode

    // Default values
    private static final int DEFAULT_PLAYERS = 2;
    private static final int DEFAULT_CARDS = 13;
    private static final int DEFAULT_ROUNDS = 3;

    private GameSettings() {
        resetToDefault();
    }

    // Singleton: getInstance()
    public static GameSettings getInstance() {
        if (instance == null) {
            instance = new GameSettings();
        }
        return instance;
    }

    public void resetToDefault() {
        this.numberOfPlayers = DEFAULT_PLAYERS;
        this.cardsPerPlayer = DEFAULT_CARDS;
        this.aiDifficulty = ComputerPlayer.Difficulty.MEDIUM;
        this.soundEnabled = true;
        this.animationEnabled = true;
        this.playerName = "ผู้เล่น 1";
        this.maxRounds = DEFAULT_ROUNDS;
        this.showAICards = false;
    }

    // Encapsulation: Getters & Setters
    public int getNumberOfPlayers() { return numberOfPlayers; }
    public void setNumberOfPlayers(int n) {
        if (n >= 2 && n <= 4) this.numberOfPlayers = n;
    }

    public int getCardsPerPlayer() { return cardsPerPlayer; }
    public void setCardsPerPlayer(int n) {
        if (n >= 5 && n <= 13) this.cardsPerPlayer = n;
    }

    public ComputerPlayer.Difficulty getAiDifficulty() { return aiDifficulty; }
    public void setAiDifficulty(ComputerPlayer.Difficulty d) { this.aiDifficulty = d; }

    public boolean isSoundEnabled() { return soundEnabled; }
    public void setSoundEnabled(boolean b) { this.soundEnabled = b; }

    public boolean isAnimationEnabled() { return animationEnabled; }
    public void setAnimationEnabled(boolean b) { this.animationEnabled = b; }

    public String getPlayerName() { return playerName; }
    public void setPlayerName(String name) {
        if (name != null && !name.trim().isEmpty()) this.playerName = name.trim();
    }

    public int getMaxRounds() { return maxRounds; }
    public void setMaxRounds(int n) {
        if (n >= 1 && n <= 10) this.maxRounds = n;
    }

    public boolean isShowAICards() { return showAICards; }
    public void setShowAICards(boolean b) { this.showAICards = b; }

    @Override
    public String toString() {
        return "GameSettings{players=" + numberOfPlayers +
               ", cards=" + cardsPerPlayer +
               ", difficulty=" + aiDifficulty +
               ", rounds=" + maxRounds + "}";
    }
}
