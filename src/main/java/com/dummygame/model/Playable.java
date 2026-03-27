package com.dummygame.model;

/**
 * Interface: Playable
 * หลักการ OOP: Interface Class
 * กำหนด contract สำหรับ object ที่สามารถเล่นเกมได้
 */
public interface Playable {
    void drawCard(Deck deck);
    void discardCard(Card card, DiscardPile discardPile);
    boolean isWinner();
    int calculateScore();
}
