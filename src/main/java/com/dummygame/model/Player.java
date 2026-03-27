package com.dummygame.model;

import java.util.ArrayList;
import java.util.List;

public abstract class Player implements Playable {

    protected String name;
    protected List<Card> hand;
    protected List<CardGroup> melds;
    protected int score;
    protected boolean isMyTurn;
    protected int gamesWon;
    protected int totalScore;

    public Player(String name) {
        this.name = name;
        this.hand = new ArrayList<>();
        this.melds = new ArrayList<>();
        this.score = 0;
        this.isMyTurn = false;
        this.gamesWon = 0;
        this.totalScore = 0;
    }

    public abstract String getPlayerType();
    public abstract Card chooseCardToDiscard();
    public abstract boolean shouldDrawFromDiscard(Card topDiscard);

    @Override
    public void drawCard(Deck deck) {
        Card card = deck.dealCard();
        if (card != null) { card.setFaceUp(true); hand.add(card); }
    }

    public void drawCard(DiscardPile discardPile) {
        Card card = discardPile.takeTopCard();
        if (card != null) { card.setFaceUp(true); hand.add(card); }
    }

    @Override
    public void discardCard(Card card, DiscardPile discardPile) {
        if (hand.remove(card)) discardPile.addCard(card);
    }

    @Override
    public boolean isWinner() { return hand.isEmpty(); }

    @Override
    public int calculateScore() {
        int total = 0;
        for (Card card : hand) total += card.getDummyScore();
        return total;
    }

    public void addCardToHand(Card card) { card.setFaceUp(true); hand.add(card); }
    public boolean removeCardFromHand(Card card) { return hand.remove(card); }

    public void addMeld(CardGroup group) {
        melds.add(group);
        for (Card card : group.getCards()) hand.remove(card);
    }

    public void clearHand() { hand.clear(); melds.clear(); }
    public int getHandSize() { return hand.size(); }
    public boolean hasCard(Card card) { return hand.contains(card); }

    public void addToScore(int points) { this.score += points; this.totalScore += points; }
    public void incrementWins() { gamesWon++; }
    public void resetRoundScore() { score = 0; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<Card> getHand() { return new ArrayList<>(hand); }
    /** Sort the actual hand list (not a copy) */
    public void sortHand() {
        java.util.Collections.sort(hand);
    }
    /** Return the actual hand list for direct modification */
    public List<Card> getHandDirect() { return hand; }
    public List<CardGroup> getMelds() { return new ArrayList<>(melds); }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public boolean isMyTurn() { return isMyTurn; }
    public void setMyTurn(boolean myTurn) { this.isMyTurn = myTurn; }
    public int getGamesWon() { return gamesWon; }
    public int getTotalScore() { return totalScore; }

    @Override
    public String toString() {
        return name + " [" + getPlayerType() + "] Hand:" + hand.size() + " Score:" + score;
    }
}
