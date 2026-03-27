package com.dummygame.model;

/**
 * Class: HumanPlayer (ผู้เล่นจริง)
 * หลักการ OOP: Inheritance (extends Player), Overriding
 * ผู้เล่นจริงที่ควบคุมโดยผู้ใช้งาน
 */
public class HumanPlayer extends Player {

    private Card pendingDiscard;    // ไพ่ที่กำลังจะทิ้ง
    private boolean hasDrawn;       // ตรวจสอบว่าหยิบไพ่แล้วหรือยัง

    public HumanPlayer(String name) {
        super(name);  // Inheritance: เรียก constructor ของ Player
        this.pendingDiscard = null;
        this.hasDrawn = false;
    }

    /**
     * Overriding: Override getPlayerType() จาก Player
     * Polymorphism: แต่ละ subclass return ค่าต่างกัน
     */
    @Override
    public String getPlayerType() {
        return "ผู้เล่น";
    }

    /**
     * Overriding: Override chooseCardToDiscard()
     * สำหรับ HumanPlayer จะถูกเซตจาก GUI
     */
    @Override
    public Card chooseCardToDiscard() {
        return pendingDiscard;
    }

    /**
     * Overriding: Override shouldDrawFromDiscard()
     * สำหรับ HumanPlayer จะถูกเซตจาก GUI (user click)
     */
    @Override
    public boolean shouldDrawFromDiscard(Card topDiscard) {
        // ถูก override โดย GUI interaction
        return false;
    }

    /**
     * Overriding: Override calculateScore() - เพิ่ม bonus logic สำหรับ HumanPlayer
     */
    @Override
    public int calculateScore() {
        int baseScore = super.calculateScore();  // เรียก parent method
        return baseScore;
    }

    // ===== Human-specific methods =====

    public void setPendingDiscard(Card card) {
        this.pendingDiscard = card;
    }

    public Card getPendingDiscard() {
        return pendingDiscard;
    }

    public void clearPendingDiscard() {
        this.pendingDiscard = null;
    }

    public boolean isHasDrawn() { return hasDrawn; }
    public void setHasDrawn(boolean hasDrawn) { this.hasDrawn = hasDrawn; }

    @Override
    public String toString() {
        return "HumanPlayer{" + getName() + ", hand=" + getHand().size() + "}";
    }
}
