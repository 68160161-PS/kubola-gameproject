package com.dummygame.model;

import java.awt.*;
import java.io.Serializable;

public class Card implements Comparable<Card>, Serializable {

    private final Rank rank;
    private final Suit suit;
    private boolean faceUp;
    private boolean selected;

    public enum Suit {
        CLUBS("♣", Color.BLACK, "ดอกจิก"),
        DIAMONDS("♦", Color.RED, "ข้าวหลามตัด"),
        SPADES("♠", Color.BLACK, "โพดำ"),
        HEARTS("♥", Color.RED, "โพแดง");

        private final String symbol;
        private final Color color;
        private final String thaiName;

        Suit(String symbol, Color color, String thaiName) {
            this.symbol = symbol;
            this.color = color;
            this.thaiName = thaiName;
        }

        public String getSymbol() { return symbol; }
        public Color getColor() { return color; }
        public String getThaiName() { return thaiName; }
    }

    public enum Rank {
        ACE("A", 1), TWO("2", 2), THREE("3", 3), FOUR("4", 4),
        FIVE("5", 5), SIX("6", 6), SEVEN("7", 7), EIGHT("8", 8),
        NINE("9", 9), TEN("10", 10), JACK("J", 11), QUEEN("Q", 12), KING("K", 13);

        private final String symbol;
        private final int value;

        Rank(String symbol, int value) {
            this.symbol = symbol;
            this.value = value;
        }

        public String getSymbol() { return symbol; }
        public int getValue() { return value; }
    }

    public Card(Rank rank, Suit suit) {
        this.rank = rank;
        this.suit = suit;
        this.faceUp = false;
        this.selected = false;
    }

    public Rank getRank() { return rank; }
    public Suit getSuit() { return suit; }
    public boolean isFaceUp() { return faceUp; }
    public boolean isSelected() { return selected; }
    public void setFaceUp(boolean faceUp) { this.faceUp = faceUp; }
    public void setSelected(boolean selected) { this.selected = selected; }



    public int getValue() { return rank.getValue(); }
    public String getDisplayName() { return rank.getSymbol() + suit.getSymbol(); }
    public boolean isRed() { return suit == Suit.HEARTS || suit == Suit.DIAMONDS; }

    /** สเปโตร = 2♣ หรือ Q♠ */
    public boolean isSpetro() {
        return (rank == Rank.TWO && suit == Suit.CLUBS) ||
               (rank == Rank.QUEEN && suit == Suit.SPADES);
    }

    public int getDummyScore() {
        if (isSpetro()) return 50;
        switch (rank) {
            case ACE: return 15;
            case TEN: case JACK: case QUEEN: case KING: return 10;
            default: return 5; // 2-9
        }
    }

    public boolean canFormSequenceWith(Card other) {
        if (this.suit != other.suit) return false;
        int diff = Math.abs(this.rank.ordinal() - other.rank.ordinal());
        return diff == 1;
    }

    public boolean canFormSetWith(Card other) {
        return this.rank == other.rank && this.suit != other.suit;
    }

    /**
     * sortOrder สำหรับเรียงไพ่: A อยู่หลัง K (ordinal A=0 → map เป็น 13)
     * ดังนั้น 2(1)<3(2)<...<K(12)<A(13)
     */
    public int getSortOrder() {
        return rank == Rank.ACE ? 13 : rank.ordinal() - 1; // 2=1,3=2,...,K=12,A=13
    }

    @Override
    public int compareTo(Card other) {
        int suitCompare = this.suit.ordinal() - other.suit.ordinal();
        if (suitCompare != 0) return suitCompare;
        return this.getSortOrder() - other.getSortOrder();
    }

    @Override
    public String toString() { return rank.getSymbol() + suit.getSymbol(); }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Card)) return false;
        Card other = (Card) obj;
        return this.rank == other.rank && this.suit == other.suit;
    }

    @Override
    public int hashCode() { return 31 * rank.ordinal() + suit.ordinal(); }
}
