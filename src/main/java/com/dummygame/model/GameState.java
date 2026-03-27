package com.dummygame.model;

import java.util.ArrayList;
import java.util.List;

public class GameState {

    public enum Phase {
        WAITING("รอเริ่มเกม"),
        PLAYER_DRAW("เฟส 1: หยิบไพ่"),
        PLAYER_MELD_DISCARD("เฟส 2-3: เกิด/ทิ้ง"),
        AI_THINKING("AI กำลังคิด..."),
        ROUND_OVER("จบรอบ"),
        GAME_OVER("จบเกม");

        private final String displayName;
        Phase(String name) { this.displayName = name; }
        public String getDisplayName() { return displayName; }
    }

    private Deck deck;
    private DiscardPile discardPile;
    private List<Player> players;
    private int currentPlayerIndex;
    private Phase currentPhase;
    // ไม่มีระบบรอบแล้ว - เล่นจบเกมเดียว
    @SuppressWarnings("unused")
    private int currentRound = 1;
    @SuppressWarnings("unused")
    private int maxRounds = 1;
    private Player roundWinner;
    private Player gameWinner;
    private String lastAction;
    private List<String> gameLog;

    // กองเกิดบนโต๊ะ แยกตามผู้เล่น
    private List<CardGroup> tableMelds;

    // flags เทิร์นปัจจุบัน
    private boolean drawnFromDiscard;
    private boolean drawnFromDeck;
    private boolean hasMeldedThisTurn;
    // ผู้เล่นที่เคยเกิดไปแล้วในเกมนี้ (ไม่ต้องบังคับจั่วทิ้งอีก)
    private java.util.Set<String> playersWhoEverMelded;

    // ไพ่ที่ถูกหยิบจากกองทิ้งในเทิร์นนี้ (สำหรับตรวจสอบ meld)
    private List<Card> cardsDrawnFromDiscard;

    // คะแนน meld สะสมของแต่ละผู้เล่น
    private java.util.Map<String, Integer> meldScores;
    // ระบบพิเศษ
    private Card headCard;
    private boolean headCardClaimed;
    private String knockoutPlayer;
    private java.util.List<String> knockoutVictims;
    private java.util.List<String> spetroEvents;
    private boolean deckout;         // จบเกมเพราะไพ่กองหมด

    public GameState(int maxRounds) {
        this.deck = new Deck();
        this.discardPile = new DiscardPile();
        this.players = new ArrayList<>();
        this.currentPlayerIndex = 0;
        this.currentPhase = Phase.WAITING;
        this.currentRound = 1;
        this.maxRounds = maxRounds;
        this.gameLog = new ArrayList<>();
        this.lastAction = "";
        this.tableMelds = new ArrayList<>();
        this.cardsDrawnFromDiscard = new ArrayList<>();
        this.meldScores = new java.util.HashMap<>();
        this.playersWhoEverMelded = new java.util.HashSet<>();
        this.headCardClaimed = false;
        this.knockoutVictims = new java.util.ArrayList<>();
        this.spetroEvents = new java.util.ArrayList<>();
        this.deckout = false;
    }

    public void addPlayer(Player player) { players.add(player); }

    public Player getCurrentPlayer() {
        if (players.isEmpty()) return null;
        return players.get(currentPlayerIndex);
    }

    public void nextTurn() {
        if (!players.isEmpty()) {
            players.get(currentPlayerIndex).setMyTurn(false);
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
            players.get(currentPlayerIndex).setMyTurn(true);
            currentPhase = Phase.PLAYER_DRAW;
            resetTurnFlags();
        }
    }

    public void resetTurnFlags() {
        drawnFromDiscard = false;
        drawnFromDeck = false;
        hasMeldedThisTurn = false;
        cardsDrawnFromDiscard.clear();
    }

    public void addLog(String message) {
        gameLog.add(message);
        if (gameLog.size() > 100) gameLog.remove(0);
        this.lastAction = message;
    }

    public boolean isLastRound() { return currentRound >= maxRounds; }

    public void addTableMeld(CardGroup group) { tableMelds.add(group); }
    public List<CardGroup> getTableMelds() { return new ArrayList<>(tableMelds); }
    public List<CardGroup> getTableMeldsDirect() { return tableMelds; }
    public void clearTableMelds() { tableMelds.clear(); }

    // Getters & Setters
    public Deck getDeck() { return deck; }
    public DiscardPile getDiscardPile() { return discardPile; }
    public List<Player> getPlayers() { return players; }
    public int getCurrentPlayerIndex() { return currentPlayerIndex; }
    public Phase getCurrentPhase() { return currentPhase; }
    public void setCurrentPhase(Phase phase) { this.currentPhase = phase; }
    public int getCurrentRound() { return currentRound; }
    public void setCurrentRound(int round) { this.currentRound = round; }
    public int getMaxRounds() { return maxRounds; }
    public Player getRoundWinner() { return roundWinner; }
    public void setRoundWinner(Player player) { this.roundWinner = player; }
    public Player getGameWinner() { return gameWinner; }
    public void setGameWinner(Player player) { this.gameWinner = player; }
    public String getLastAction() { return lastAction; }
    public List<String> getGameLog() { return new ArrayList<>(gameLog); }

    public boolean isDrawnFromDiscard() { return drawnFromDiscard; }
    public void setDrawnFromDiscard(boolean v) { drawnFromDiscard = v; }
    public boolean isDrawnFromDeck() { return drawnFromDeck; }
    public void setDrawnFromDeck(boolean v) { drawnFromDeck = v; }
    public boolean isHasMeldedThisTurn() { return hasMeldedThisTurn; }
    public void setHasMeldedThisTurn(boolean v) { hasMeldedThisTurn = v; }
    public List<Card> getCardsDrawnFromDiscard() { return cardsDrawnFromDiscard; }
    public void addCardDrawnFromDiscard(Card c) { cardsDrawnFromDiscard.add(c); }

    public void addMeldScore(String playerName, int pts) {
        meldScores.merge(playerName, pts, Integer::sum);
    }
    public int getMeldScore(String playerName) {
        return meldScores.getOrDefault(playerName, 0);
    }
    public void clearMeldScores() {
        meldScores.clear();
        headCard = null;
        headCardClaimed = false;
        knockoutPlayer = null;
        knockoutVictims.clear();
        spetroEvents.clear();
        playersWhoEverMelded.clear();
        deckout = false;
    }

    public boolean isDeckout() { return deckout; }
    public void setDeckout(boolean v) { this.deckout = v; }

    public boolean hasPlayerEverMelded(String playerName) {
        return playersWhoEverMelded.contains(playerName);
    }
    public void markPlayerMelded(String playerName) {
        playersWhoEverMelded.add(playerName);
    }

    public Card getHeadCard() { return headCard; }
    public void setHeadCard(Card c) { this.headCard = c; }
    public boolean isHeadCardClaimed() { return headCardClaimed; }
    public void setHeadCardClaimed(boolean v) { this.headCardClaimed = v; }
    public String getKnockoutPlayer() { return knockoutPlayer; }
    public void setKnockoutPlayer(String name) { this.knockoutPlayer = name; }
    public java.util.List<String> getKnockoutVictims() { return knockoutVictims; }
    public void addKnockoutVictim(String name) { knockoutVictims.add(name); }
    public java.util.List<String> getSpetroEvents() { return spetroEvents; }
    public void addSpetroEvent(String msg) { spetroEvents.add(msg); }
}
