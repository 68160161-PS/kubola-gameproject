package com.dummygame.model;

import java.util.*;

/**
 * Class: ComputerPlayer (AI ผู้เล่น)
 * หลักการ OOP: Inheritance (extends Player), Overriding, Polymorphism
 * ผู้เล่น AI ที่ควบคุมโดยคอมพิวเตอร์ มี difficulty level ต่างกัน
 */
public class ComputerPlayer extends Player {

    /**
     * Enum: Difficulty ระดับความยาก
     */
    public enum Difficulty {
        EASY("ง่าย"),
        MEDIUM("ปานกลาง"),
        HARD("ยาก");

        private final String displayName;
        Difficulty(String name) { this.displayName = name; }
        public String getDisplayName() { return displayName; }
    }

    // Encapsulation: private fields ของ ComputerPlayer
    private Difficulty difficulty;
    private Random random;
    private long thinkingDelay;   // หน่วง ms จำลองการคิด

    public ComputerPlayer(String name, Difficulty difficulty) {
        super(name);  // Inheritance: เรียก constructor ของ Player
        this.difficulty = difficulty;
        this.random = new Random();
        setThinkingDelay();
    }

    /**
     * Overloading: Constructor ที่ไม่ระบุ difficulty (default MEDIUM)
     */
    public ComputerPlayer(String name) {
        this(name, Difficulty.MEDIUM);
    }

    private void setThinkingDelay() {
        switch (difficulty) {
            case EASY:   thinkingDelay = 800; break;
            case MEDIUM: thinkingDelay = 500; break;
            case HARD:   thinkingDelay = 300; break;
        }
    }

    /**
     * Overriding: Override getPlayerType()
     * Polymorphism: return ค่าต่างจาก HumanPlayer
     */
    @Override
    public String getPlayerType() {
        return "คอมพิวเตอร์ (" + difficulty.getDisplayName() + ")";
    }

    /**
     * Overriding: AI เลือกไพ่ที่จะทิ้ง
     * Logic: ทิ้งไพ่ที่มีคะแนนสูงสุด และไม่อยู่ในกลุ่มที่ใกล้จะสำเร็จ
     */
    @Override
    public Card chooseCardToDiscard() {
        if (hand.isEmpty()) return null;

        switch (difficulty) {
            case EASY:    return chooseDiscardEasy();
            case MEDIUM:  return chooseDiscardMedium();
            case HARD:    return chooseDiscardHard();
            default:      return hand.get(0);
        }
    }

    /**
     * Easy: สุ่มทิ้ง
     */
    private Card chooseDiscardEasy() {
        return hand.get(random.nextInt(hand.size()));
    }

    /**
     * Medium: ทิ้งไพ่ที่มีค่าสูงสุด
     */
    private Card chooseDiscardMedium() {
        Card worstCard = hand.get(0);
        for (Card card : hand) {
            if (card.getValue() > worstCard.getValue()) {
                worstCard = card;
            }
        }
        return worstCard;
    }

    /**
     * Hard: วิเคราะห์ไพ่ในมือ ทิ้งไพ่ที่ไม่มีประโยชน์มากที่สุด
     */
    private Card chooseDiscardHard() {
        // คำนวณ "usefulness" ของแต่ละไพ่
        Card leastUseful = null;
        int lowestUtility = Integer.MAX_VALUE;

        for (Card candidate : hand) {
            int utility = calculateCardUtility(candidate);
            if (utility < lowestUtility) {
                lowestUtility = utility;
                leastUseful = candidate;
            }
        }
        return leastUseful != null ? leastUseful : hand.get(0);
    }

    /**
     * คำนวณ utility ของไพ่ (Hard AI)
     */
    private int calculateCardUtility(Card card) {
        int utility = 0;
        for (Card other : hand) {
            if (other.equals(card)) continue;
            if (card.canFormSequenceWith(other)) utility += 3;
            if (card.canFormSetWith(other)) utility += 2;
        }
        // ลด utility ถ้าไพ่มีค่าสูง
        utility -= (card.getValue() / 3);
        return utility;
    }

    /**
     * Overriding: AI ตัดสินใจว่าจะหยิบจากกองทิ้งหรือกองหลัก
     */
    @Override
    public boolean shouldDrawFromDiscard(Card topDiscard) {
        if (topDiscard == null) return false;

        switch (difficulty) {
            case EASY:   return random.nextBoolean();
            case MEDIUM: return shouldTakeDiscardMedium(topDiscard);
            case HARD:   return shouldTakeDiscardHard(topDiscard);
            default:     return false;
        }
    }

    private boolean shouldTakeDiscardMedium(Card topDiscard) {
        for (Card handCard : hand) {
            if (topDiscard.canFormSequenceWith(handCard)) return true;
            if (topDiscard.canFormSetWith(handCard)) return true;
        }
        return false;
    }

    private boolean shouldTakeDiscardHard(Card topDiscard) {
        int matchCount = 0;
        for (Card handCard : hand) {
            if (topDiscard.canFormSequenceWith(handCard)) matchCount++;
            if (topDiscard.canFormSetWith(handCard)) matchCount++;
        }
        return matchCount >= 1;
    }

    /**
     * AI ตรวจสอบและ meld ไพ่ที่สามารถจัดกลุ่มได้
     */
    public List<CardGroup> findPossibleMelds() {
        List<CardGroup> possibleMelds = new ArrayList<>();

        // หา Sets (ไพ่ตอง)
        Map<Card.Rank, List<Card>> rankGroups = new HashMap<>();
        for (Card card : hand) {
            rankGroups.computeIfAbsent(card.getRank(), k -> new ArrayList<>()).add(card);
        }
        for (Map.Entry<Card.Rank, List<Card>> entry : rankGroups.entrySet()) {
            if (entry.getValue().size() >= 3) {
                CardGroup group = new CardGroup(entry.getValue().subList(0, 3));
                if (group.isValidSet()) {
                    possibleMelds.add(group);
                }
            }
        }

        // หา Sequences (ไพ่เรียง)
        Map<Card.Suit, List<Card>> suitGroups = new HashMap<>();
        for (Card card : hand) {
            suitGroups.computeIfAbsent(card.getSuit(), k -> new ArrayList<>()).add(card);
        }
        for (Map.Entry<Card.Suit, List<Card>> entry : suitGroups.entrySet()) {
            List<Card> suitCards = entry.getValue();
            Collections.sort(suitCards);
            List<Card> seq = new ArrayList<>();
            seq.add(suitCards.get(0));
            for (int i = 1; i < suitCards.size(); i++) {
                Card prev = suitCards.get(i - 1);
                Card curr = suitCards.get(i);
                if (curr.getRank().ordinal() - prev.getRank().ordinal() == 1) {
                    seq.add(curr);
                } else {
                    if (seq.size() >= 3) {
                        possibleMelds.add(new CardGroup(new ArrayList<>(seq)));
                    }
                    seq.clear();
                    seq.add(curr);
                }
            }
            if (seq.size() >= 3) {
                possibleMelds.add(new CardGroup(new ArrayList<>(seq)));
            }
        }

        return possibleMelds;
    }

    public long getThinkingDelay() { return thinkingDelay; }
    public Difficulty getDifficulty() { return difficulty; }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
        setThinkingDelay();
    }

    @Override
    public String toString() {
        return "ComputerPlayer{" + getName() + ", difficulty=" + difficulty + ", hand=" + getHand().size() + "}";
    }
}
