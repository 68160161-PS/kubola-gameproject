package com.dummygame.model;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CardGroup {

    public enum GroupType {
        SEQUENCE("ไพ่เรียง (Sequence)"),
        SET("ไพ่ตอง (Set)"),
        NONE("ไม่มีกลุ่ม");

        private final String displayName;
        GroupType(String d) { this.displayName = d; }
        public String getDisplayName() { return displayName; }
    }

    private List<Card> cards;
    private GroupType type;
    private String ownerName;

    public CardGroup() { cards = new ArrayList<>(); type = GroupType.NONE; }

    public CardGroup(List<Card> cards) {
        this.cards = new ArrayList<>(cards);
        this.type = detectType();
    }

    public CardGroup(List<Card> cards, String ownerName) {
        this.cards = new ArrayList<>(cards);
        this.type = detectType();
        this.ownerName = ownerName;
    }

    public void addCard(Card card) {
        cards.add(card);
        // sort ตาม suit แล้ว sortOrder เพื่อให้ detectType ทำงานถูกต้อง
        cards.sort((a, b) -> {
            int s = a.getSuit().ordinal() - b.getSuit().ordinal();
            if (s != 0) return s;
            return a.getSortOrder() - b.getSortOrder();
        });
        this.type = detectType();
    }

    public void removeCard(Card card) { cards.remove(card); this.type = detectType(); }

    // ===== Core Validation =====

    public boolean isValid() {
        if (cards.size() < 3) return false;
        return isValidSequence() || isValidSet();
    }

    /**
     * Straight Flush: ไพ่ดอกเดียวกัน เรียงติดกันทุกใบ ไม่จำกัดจำนวน (3+)
     * ลำดับ: 2=1, 3=2, ..., K=12, A=13
     * รองรับ Q K A แต่ห้าม A 2 3
     */
    public boolean isValidSequence() {
        if (cards.size() < 3) return false;
        List<Card> sorted = sortedBySortOrder(cards);
        // ดอกเดียวกันทุกใบ
        Card.Suit suit = sorted.get(0).getSuit();
        for (Card c : sorted) if (c.getSuit() != suit) return false;
        // เรียงติดกันทุกช่อง
        for (int i = 1; i < sorted.size(); i++) {
            int diff = sorted.get(i).getSortOrder() - sorted.get(i-1).getSortOrder();
            if (diff != 1) return false;
        }
        // ห้าม A 2 3 (A ต้องต่อจาก K เท่านั้น)
        boolean hasAce = sorted.stream().anyMatch(c -> c.getRank() == Card.Rank.ACE);
        boolean hasTwo = sorted.stream().anyMatch(c -> c.getRank() == Card.Rank.TWO);
        return !(hasAce && hasTwo);
    }

    /**
     * Three/Four of a Kind: ไพ่หน้าเดียวกัน ต่างดอก จำนวน 3-4 ใบ
     */
    public boolean isValidSet() {
        if (cards.size() < 3 || cards.size() > 4) return false;
        Card.Rank rank = cards.get(0).getRank();
        List<Card.Suit> suits = new ArrayList<>();
        for (Card c : cards) {
            if (c.getRank() != rank) return false;
            if (suits.contains(c.getSuit())) return false;
            suits.add(c.getSuit());
        }
        return true;
    }

    private GroupType detectType() {
        if (isValidSequence()) return GroupType.SEQUENCE;
        if (isValidSet()) return GroupType.SET;
        return GroupType.NONE;
    }

    // ===== Append Logic =====

    /**
     * ตรวจว่าไพ่ใบนี้ฝากกับกองได้หรือไม่
     *
     * SEQUENCE: ลองเพิ่มไพ่แล้วตรวจว่า sequence ยังถูกต้อง
     *   - ต่อหน้า (sortOrder ต่ำกว่าใบแรก) หรือต่อหลัง (sortOrder สูงกว่าใบสุดท้าย)
     *   - ดอกต้องตรงกัน
     *   - ต้องเรียงติดกันทุกช่อง
     *
     * SET: หน้าเดียวกัน ต่างดอก ยังไม่ครบ 4 ใบ
     */
    public boolean canAppendCard(Card card) {
        if (type == GroupType.SEQUENCE) {
            return canAppendSequence(card);
        } else if (type == GroupType.SET) {
            return canAppendSet(card);
        }
        return false;
    }

    private boolean canAppendSequence(Card card) {
        List<Card> sorted = sortedBySortOrder(cards);
        // ดอกต้องตรงกัน
        if (card.getSuit() != sorted.get(0).getSuit()) return false;
        int minOrder = sorted.get(0).getSortOrder();
        int maxOrder = sorted.get(sorted.size()-1).getSortOrder();
        int newOrder = card.getSortOrder();
        // ต้องต่อหน้าหรือต่อหลังติดกัน
        boolean fitsAfter = (newOrder == maxOrder + 1);
        boolean fitsBefore = (newOrder == minOrder - 1);
        if (!fitsAfter && !fitsBefore) return false;
        // ห้าม A 2 3: ถ้าจะต่อ A หน้า 2 หรือต่อ 2 หลัง A
        boolean hasAce = sorted.stream().anyMatch(c -> c.getRank() == Card.Rank.ACE);
        boolean hasTwo = sorted.stream().anyMatch(c -> c.getRank() == Card.Rank.TWO);
        if (card.getRank() == Card.Rank.ACE && hasTwo) return false;
        if (card.getRank() == Card.Rank.TWO && hasAce) return false;
        return true;
    }

    private boolean canAppendSet(Card card) {
        if (cards.size() >= 4) return false;
        if (card.getRank() != cards.get(0).getRank()) return false;
        for (Card c : cards) if (c.getSuit() == card.getSuit()) return false;
        return true;
    }

    // ===== Utilities =====

    private static List<Card> sortedBySortOrder(List<Card> src) {
        return src.stream()
            .sorted((a, b) -> a.getSortOrder() - b.getSortOrder())
            .collect(Collectors.toList());
    }

    public int calculatePoints() {
        int total = 0;
        for (Card c : cards) total += c.getDummyScore();
        return total;
    }

    public List<Card> getCards() { return new ArrayList<>(cards); }
    public GroupType getType() { return type; }
    public int size() { return cards.size(); }
    public boolean isEmpty() { return cards.isEmpty(); }
    public void clear() { cards.clear(); type = GroupType.NONE; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String o) { this.ownerName = o; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        List<Card> sorted = sortedBySortOrder(cards);
        for (int i = 0; i < sorted.size(); i++) {
            sb.append(sorted.get(i));
            if (i < sorted.size()-1) sb.append(", ");
        }
        sb.append("] (").append(type.getDisplayName()).append(")");
        return sb.toString();
    }
}
