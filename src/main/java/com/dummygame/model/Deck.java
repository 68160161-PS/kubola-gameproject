package com.dummygame.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Class: Deck (กองไพ่)
 * หลักการ OOP: Encapsulation, Association (มี Card หลายใบ)
 * จัดการกองไพ่หลัก
 */
public class Deck {

    // Encapsulation: private fields
    private List<Card> cards;
    private int initialSize;

    public Deck() {
        cards = new ArrayList<>();
        initializeDeck();
    }

    /** ตรวจไพ่ซ้ำ: คืน true ถ้าไพ่ใบนี้ยังอยู่ในกอง */
    public boolean containsCard(Card card) {
        for (Card c : cards) {
            if (c.equals(card)) return true;
        }
        return false;
    }

    /**
     * สร้างไพ่ครบ 52 ใบ
     */
    private void initializeDeck() {
        cards.clear();
        for (Card.Suit suit : Card.Suit.values()) {
            for (Card.Rank rank : Card.Rank.values()) {
                cards.add(new Card(rank, suit));
            }
        }
        this.initialSize = cards.size();
    }

    /**
     * สับไพ่
     */
    public void shuffle() {
        Collections.shuffle(cards);
    }

    /**
     * แจกไพ่หนึ่งใบจากด้านบนของกอง
     */
    public Card dealCard() {
        if (isEmpty()) {
            return null;
        }
        Card card = cards.remove(cards.size() - 1);
        card.setFaceUp(false);
        return card;
    }

    /**
     * Overloading: แจกไพ่หลายใบ
     */
    public List<Card> dealCards(int count) {
        List<Card> dealtCards = new ArrayList<>();
        for (int i = 0; i < count && !isEmpty(); i++) {
            dealtCards.add(dealCard());
        }
        return dealtCards;
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    public int size() {
        return cards.size();
    }

    public void reset() {
        initializeDeck();
        shuffle();
    }

    // Encapsulation: Getters
    public List<Card> getCards() {
        return Collections.unmodifiableList(cards);
    }

    public int getInitialSize() {
        return initialSize;
    }

    @Override
    public String toString() {
        return "Deck{cards=" + cards.size() + " remaining}";
    }
}
