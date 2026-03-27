package com.dummygame.model;

import java.util.ArrayList;
import java.util.List;

public class DiscardPile {

    private List<Card> pile;

    public DiscardPile() {
        pile = new ArrayList<>();
    }

    public void addCard(Card card) {
        card.setFaceUp(true);
        // ป้องกันไพ่ซ้ำ: ถ้ามีอยู่แล้วให้ลบก่อน (กรณีไพ่ถูกโยนกลับ)
        pile.removeIf(c -> c.equals(card));
        pile.add(card);
    }

    /** หยิบไพ่ใบบนสุด */
    public Card takeTopCard() {
        if (pile.isEmpty()) return null;
        return pile.remove(pile.size() - 1);
    }

    /**
     * หยิบไพ่ตั้งแต่ index ที่กำหนดไปถึงบนสุดทั้งหมด
     * (เพื่อให้หยิบกองสะสมบนไพ่ที่เลือกมาด้วย)
     */
    public List<Card> takeCardsFrom(int fromIndex) {
        if (fromIndex < 0 || fromIndex >= pile.size()) return new ArrayList<>();
        List<Card> taken = new ArrayList<>(pile.subList(fromIndex, pile.size()));
        pile.subList(fromIndex, pile.size()).clear();
        return taken;
    }

    /** หา index ของไพ่ใบนี้ในกอง (-1 ถ้าไม่เจอ) */
    public int indexOf(Card card) {
        for (int i = pile.size() - 1; i >= 0; i--) {
            if (pile.get(i).equals(card)) return i;
        }
        return -1;
    }

    public Card peekTopCard() {
        if (pile.isEmpty()) return null;
        return pile.get(pile.size() - 1);
    }

    public Card peekCardAt(int index) {
        if (index < 0 || index >= pile.size()) return null;
        return pile.get(index);
    }

    public boolean isEmpty() { return pile.isEmpty(); }
    public int size() { return pile.size(); }
    public void clear() { pile.clear(); }
    public List<Card> getAllCards() { return new ArrayList<>(pile); }
}
