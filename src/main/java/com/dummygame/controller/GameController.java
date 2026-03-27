package com.dummygame.controller;

import com.dummygame.model.*;
import java.util.ArrayList;
import java.util.List;

public class GameController {

    private GameState gameState;
    private GameSettings settings;
    private List<GameObserver> observers;

    public GameController() {
        this.settings = GameSettings.getInstance();
        this.observers = new ArrayList<>();
    }

    public void addObserver(GameObserver obs) { observers.add(obs); }
    public void removeObserver(GameObserver obs) { observers.remove(obs); }

    private void notifyStateChanged(String event, Object data) {
        for (GameObserver obs : observers) obs.onGameStateChanged(event, data);
    }
    private void notifyTurnChanged(Player player) {
        for (GameObserver obs : observers) obs.onTurnChanged(player);
    }
    private void notifyGameOver(Player winner) {
        for (GameObserver obs : observers) obs.onGameOver(winner);
    }

    // ===== Setup =====

    public void startNewGame() {
        gameState = new GameState(1);
        gameState.addPlayer(new HumanPlayer(settings.getPlayerName()));
        for (int i = 1; i < settings.getNumberOfPlayers(); i++)
            gameState.addPlayer(new ComputerPlayer("AI " + i, settings.getAiDifficulty()));
        startRound();
        notifyStateChanged("GAME_STARTED", gameState);
    }

    public void startRound() {
        Deck deck = gameState.getDeck();
        deck.reset();
        for (Player p : gameState.getPlayers()) { p.clearHand(); p.resetRoundScore(); }
        gameState.clearMeldScores();

        int cpp = settings.getCardsPerPlayer();
        for (int i = 0; i < cpp; i++)
            for (Player p : gameState.getPlayers()) p.drawCard(deck);

        gameState.getDiscardPile().clear();
        gameState.clearTableMelds();

        Card firstCard = deck.dealCard();
        if (firstCard != null) {
            firstCard.setFaceUp(true);
            gameState.getDiscardPile().addCard(firstCard);
            gameState.setHeadCard(firstCard);
            gameState.setHeadCardClaimed(false);
            String bonus = firstCard.isSpetro() ? " (สเปโตร! +100 แต้ม)" : " (+50 แต้มหัวกอง)";
            gameState.addLog("หัวกอง: " + firstCard + bonus);
        }

        gameState.setCurrentPhase(GameState.Phase.PLAYER_DRAW);
        gameState.resetTurnFlags();
        gameState.getPlayers().get(0).setMyTurn(true);
        gameState.addLog("=== เริ่มเกม ===");
        notifyStateChanged("ROUND_STARTED", gameState);
        notifyTurnChanged(gameState.getCurrentPlayer());
    }

    // ===== เฟส 1: จั่วจากกองหลัก =====

    public boolean humanDrawFromDeck() {
        if (!isHumanTurn() || gameState.getCurrentPhase() != GameState.Phase.PLAYER_DRAW) return false;
        HumanPlayer human = getHumanPlayer();
        if (human == null) return false;
        if (gameState.isDrawnFromDiscard() || gameState.isDrawnFromDeck()) return false;
        if (gameState.getDeck().isEmpty()) { endGameDeckEmpty(); return false; }

        human.drawCard(gameState.getDeck());
        human.setHasDrawn(true);
        gameState.setDrawnFromDeck(true);
        gameState.setCurrentPhase(GameState.Phase.PLAYER_MELD_DISCARD);
        gameState.addLog(human.getName() + " จั่วจากกองหลัก");
        notifyStateChanged("CARD_DRAWN_FROM_DECK", human);
        return true;
    }

    // ===== เฟส 1: จั่วจากกองทิ้ง (ต้องเกิดได้ด้วยไพ่นั้น) =====

    public boolean humanCanMeldWithDiscardCard(int cardIndex) {
        HumanPlayer human = getHumanPlayer();
        DiscardPile pile = gameState.getDiscardPile();
        if (human == null || cardIndex < 0 || cardIndex >= pile.size()) return false;
        List<Card> takenCards = new ArrayList<>(pile.getAllCards().subList(cardIndex, pile.size()));
        List<Card> testHand = new ArrayList<>(human.getHand());
        testHand.addAll(takenCards);
        Card targetCard = pile.peekCardAt(cardIndex);
        return canFormMeldWith(testHand, targetCard);
    }

    /** ตรวจว่า hand สามารถเกิดได้โดยใช้ไพ่ required อย่างน้อย 1 ใบ */
    public boolean canFormMeldWith(List<Card> hand, Card required) {
        if (required == null) return false;
        // ลอง Set
        List<Card> sameRank = new ArrayList<>();
        for (Card c : hand) if (c.getRank() == required.getRank()) sameRank.add(c);
        if (sameRank.size() >= 3) {
            for (int size = 3; size <= Math.min(4, sameRank.size()); size++) {
                CardGroup test = new CardGroup(sameRank.subList(0, size));
                if (test.isValidSet() && sameRank.subList(0,size).contains(required)) return true;
            }
        }
        // ลอง Sequence
        List<Card> sameSuit = new ArrayList<>();
        for (Card c : hand) if (c.getSuit() == required.getSuit()) sameSuit.add(c);
        sameSuit.sort((a, b) -> a.getSortOrder() - b.getSortOrder());
        for (int start = 0; start < sameSuit.size() - 2; start++) {
            for (int end = start + 3; end <= sameSuit.size(); end++) {
                List<Card> sub = sameSuit.subList(start, end);
                if (!sub.contains(required)) continue;
                CardGroup test = new CardGroup(sub);
                if (test.isValidSequence()) return true;
            }
        }
        return false;
    }

    public boolean humanDrawFromDiscard(int cardIndex) {
        if (!isHumanTurn() || gameState.getCurrentPhase() != GameState.Phase.PLAYER_DRAW) return false;
        HumanPlayer human = getHumanPlayer();
        DiscardPile pile = gameState.getDiscardPile();
        if (human == null || pile.isEmpty()) return false;
        if (gameState.isDrawnFromDeck() || gameState.isDrawnFromDiscard()) return false;

        if (!humanCanMeldWithDiscardCard(cardIndex)) {
            gameState.addLog("⚠ หยิบจากกองทิ้งไม่ได้ — ต้องเกิดได้ด้วยไพ่ที่หยิบ");
            notifyStateChanged("DRAW_DISCARD_REJECTED", null);
            return false;
        }

        List<Card> taken = pile.takeCardsFrom(cardIndex);
        if (taken.isEmpty()) return false;

        for (Card c : taken) { c.setFaceUp(true); human.addCardToHand(c); gameState.addCardDrawnFromDiscard(c); }
        human.setHasDrawn(true);
        gameState.setDrawnFromDiscard(true);
        gameState.setCurrentPhase(GameState.Phase.PLAYER_MELD_DISCARD);
        gameState.addLog(human.getName() + " หยิบ " + taken.get(0) +
            (taken.size() > 1 ? " (+อีก " + (taken.size()-1) + " ใบ)" : "") + " จากกองทิ้ง");
        notifyStateChanged("CARD_DRAWN_FROM_DISCARD", human);
        return true;
    }

    public boolean humanDrawFromDiscard() {
        DiscardPile pile = gameState.getDiscardPile();
        if (pile.isEmpty()) return false;
        return humanDrawFromDiscard(pile.size() - 1);
    }

    // ===== เฟส 2: Meld =====

    public boolean humanMeldCards(List<Card> selectedCards) {
        if (!isHumanTurn() || gameState.getCurrentPhase() != GameState.Phase.PLAYER_MELD_DISCARD) return false;
        HumanPlayer human = getHumanPlayer();
        if (human == null || selectedCards.size() < 3) return false;

        CardGroup group = new CardGroup(selectedCards);
        if (!group.isValid()) return false;

        boolean hasEverMelded = gameState.hasPlayerEverMelded(human.getName());
        if (!hasEverMelded) {
            if (!gameState.isDrawnFromDiscard()) return false;
            boolean hasDrawnCard = selectedCards.stream().anyMatch(gameState.getCardsDrawnFromDiscard()::contains);
            if (!hasDrawnCard) return false;
        }

        group.setOwnerName(human.getName());
        human.addMeld(group);
        gameState.addTableMeld(group);
        gameState.setHasMeldedThisTurn(true);
        gameState.markPlayerMelded(human.getName());

        int pts = calcMeldScore(group, human.getName());
        gameState.addMeldScore(human.getName(), pts);
        gameState.addLog(human.getName() + " เกิด " + group + " (+" + pts + " แต้ม)");
        for (Card c : selectedCards) {
            if (c.isSpetro()) { gameState.addSpetroEvent(human.getName() + " เกิดสเปโตร " + c); notifyStateChanged("SPETRO", c); }
        }
        notifyStateChanged("MELD_PLAYED", group);
        if (checkWinCondition(human)) return true;
        notifyStateChanged("HAND_UPDATED", human);
        return true;
    }

    private int calcMeldScore(CardGroup group, String playerName) {
        int pts = group.calculatePoints();
        Card head = gameState.getHeadCard();
        if (head != null && !gameState.isHeadCardClaimed()) {
            for (Card c : group.getCards()) {
                if (c.equals(head)) {
                    int bonus = head.isSpetro() ? 100 : 50;
                    pts += bonus;
                    gameState.setHeadCardClaimed(true);
                    gameState.addLog("✨ " + playerName + " เกิดหัวกอง " + head + " (+" + bonus + " แต้ม!)");
                    break;
                }
            }
        }
        return pts;
    }

    // ===== ฝากกับกองเกิด — ฝากได้ทุกกอง ไม่จำกัดฝ่าย =====

    public boolean humanAppendToMeld(Card card, int meldIndex) {
        if (!isHumanTurn() || gameState.getCurrentPhase() != GameState.Phase.PLAYER_MELD_DISCARD) return false;
        HumanPlayer human = getHumanPlayer();
        if (human == null || !human.hasCard(card)) return false;
        // phase PLAYER_MELD_DISCARD การันตีว่าจั่วไพ่แล้ว ไม่ต้องตรวจ hasDrawn ซ้ำ

        List<CardGroup> melds = gameState.getTableMeldsDirect();
        if (meldIndex < 0 || meldIndex >= melds.size()) return false;
        CardGroup target = melds.get(meldIndex);
        if (!target.canAppendCard(card)) return false;

        target.addCard(card);
        human.removeCardFromHand(card);
        gameState.setHasMeldedThisTurn(true);
        gameState.markPlayerMelded(human.getName());

        int pts = card.getDummyScore();
        Card head = gameState.getHeadCard();
        if (head != null && !gameState.isHeadCardClaimed() && card.equals(head)) {
            int bonus = head.isSpetro() ? 100 : 50;
            pts += bonus;
            gameState.setHeadCardClaimed(true);
            gameState.addLog("✨ " + human.getName() + " ฝากหัวกอง " + head + " (+" + bonus + " แต้ม!)");
        }
        gameState.addMeldScore(human.getName(), pts);
        gameState.addLog(human.getName() + " ฝาก " + card + " (+" + pts + " แต้ม)");

        if (card.isSpetro()) { gameState.addSpetroEvent(human.getName() + " ฝากสเปโตร " + card); notifyStateChanged("SPETRO", card); }
        notifyStateChanged("CARD_APPENDED", card);
        if (checkWinCondition(human)) return true;
        notifyStateChanged("HAND_UPDATED", human);
        return true;
    }

    // ===== เฟส 3: ทิ้ง =====

    public boolean humanDiscardCard(Card card) {
        if (!isHumanTurn() || gameState.getCurrentPhase() != GameState.Phase.PLAYER_MELD_DISCARD) return false;
        HumanPlayer human = getHumanPlayer();
        if (human == null || !human.hasCard(card) || !human.isHasDrawn()) return false;

        if (gameState.isDrawnFromDiscard() && !gameState.isHasMeldedThisTurn()) {
            List<Card> drawn = gameState.getCardsDrawnFromDiscard();
            if (!drawn.isEmpty() && !drawn.contains(card)) {
                for (Card dc : new ArrayList<>(drawn)) {
                    if (human.hasCard(dc)) { human.discardCard(dc, gameState.getDiscardPile()); gameState.addLog(human.getName() + " คืน " + dc + " ลงกองทิ้ง"); }
                }
                if (!human.hasCard(card)) { finishTurn(human); return true; }
            }
        }

        human.discardCard(card, gameState.getDiscardPile());
        human.setHasDrawn(false);
        human.clearPendingDiscard();
        gameState.addLog(human.getName() + " ทิ้ง " + card);
        notifyStateChanged("CARD_DISCARDED", card);
        if (checkWinCondition(human)) return true;
        finishTurn(human);
        return true;
    }

    private void finishTurn(Player player) {
        if (player instanceof HumanPlayer) ((HumanPlayer) player).setHasDrawn(false);
        gameState.nextTurn();
        notifyStateChanged("NEXT_TURN", gameState.getCurrentPlayer());
        notifyTurnChanged(gameState.getCurrentPlayer());
        if (gameState.getCurrentPlayer() instanceof ComputerPlayer) processAITurnDelayed();
    }

    public void sortHumanHand() {
        HumanPlayer human = getHumanPlayer();
        if (human != null) human.sortHand();
    }

    // ===== AI — กฎเหมือนผู้เล่นทุกอย่าง =====

    private void processAITurnDelayed() {
        javax.swing.Timer t = new javax.swing.Timer(500, e -> processAITurn());
        t.setRepeats(false); t.start();
    }

    public void processAITurn() {
        Player current = gameState.getCurrentPlayer();
        if (!(current instanceof ComputerPlayer)) return;
        ComputerPlayer ai = (ComputerPlayer) current;
        gameState.setCurrentPhase(GameState.Phase.AI_THINKING);
        notifyStateChanged("AI_THINKING_START", ai);

        if (gameState.getDeck().isEmpty() && gameState.getDiscardPile().isEmpty()) {
            endGameDeckEmpty(); return;
        }

        boolean hasEverMelded = gameState.hasPlayerEverMelded(ai.getName());
        DiscardPile pile = gameState.getDiscardPile();
        boolean drewFromDiscard = false;

        // ===== AI ตัดสินใจจั่ว =====
        // ค้นหา index ที่ดีที่สุดในกองทิ้ง (ต่ำสุด = เก่าสุด = หยิบมาได้มากที่สุด)
        int bestDiscardIdx = aiFindBestDiscardIndex(ai, pile, hasEverMelded);

        if (bestDiscardIdx >= 0) {
            // หยิบจากกองทิ้ง: หยิบเฉพาะใบที่จำเป็นตั้งแต่ bestDiscardIdx ขึ้นไป
            List<Card> allDiscardCards = pile.getAllCards();
            Card targetCard = allDiscardCards.get(bestDiscardIdx);
            // หยิบทุกใบจาก bestDiscardIdx ขึ้นไป (ใบที่อยู่ข้างบนต้องมาด้วย)
            List<Card> taken = pile.takeCardsFrom(bestDiscardIdx);
            List<Card> usedCards = new ArrayList<>(); // ใบที่จะเกิด
            List<Card> extraCards = new ArrayList<>(); // ใบที่ติดมาแต่ไม่ได้ใช้เกิด
            // ระบุว่าใบไหนจะใช้เกิด (ใบที่ตรง targetCard และใบที่ช่วยเกิดได้)
            for (Card c : taken) {
                c.setFaceUp(true);
                ai.addCardToHand(c);
                if (c.equals(targetCard) || canFormMeldWith(new ArrayList<>(ai.getHand()), targetCard)) {
                    usedCards.add(c);
                }
                gameState.addCardDrawnFromDiscard(c);
            }
            gameState.setDrawnFromDiscard(true);
            drewFromDiscard = true;
            gameState.addLog(ai.getName() + " หยิบ " + targetCard +
                (taken.size() > 1 ? " (+อีก " + (taken.size()-1) + " ใบ)" : "") + " จากกองทิ้ง");
            notifyStateChanged("AI_DRAW_DISCARD", ai);
        } else {
            // จั่วจากกองหลัก
            if (gameState.getDeck().isEmpty()) { endGameDeckEmpty(); return; }
            ai.drawCard(gameState.getDeck());
            gameState.setDrawnFromDeck(true);
            gameState.addLog(ai.getName() + " จั่วจากกองหลัก");
            notifyStateChanged("AI_DRAW_DECK", ai);
        }

        // ===== AI Meld =====
        boolean canMeld = drewFromDiscard || hasEverMelded;
        if (canMeld) {
            boolean melded = true;
            while (melded) {
                melded = false;
                List<CardGroup> melds = findMeldsForAI(ai, hasEverMelded || gameState.isHasMeldedThisTurn());
                for (CardGroup meld : melds) {
                    if (!gameState.isHasMeldedThisTurn() && !hasEverMelded) {
                        // ครั้งแรกต้องใช้ไพ่จากทิ้ง
                        boolean hasDrawnCard = meld.getCards().stream()
                            .anyMatch(gameState.getCardsDrawnFromDiscard()::contains);
                        if (!hasDrawnCard) continue;
                    }
                    meld.setOwnerName(ai.getName());
                    ai.addMeld(meld);
                    gameState.addTableMeld(meld);
                    gameState.setHasMeldedThisTurn(true);
                    gameState.markPlayerMelded(ai.getName());
                    hasEverMelded = true;
                    int pts = calcMeldScore(meld, ai.getName());
                    gameState.addMeldScore(ai.getName(), pts);
                    gameState.addLog(ai.getName() + " เกิด " + meld + " (+" + pts + " แต้ม)");
                    for (Card c : meld.getCards()) {
                        if (c.isSpetro()) { gameState.addSpetroEvent(ai.getName() + " เกิดสเปโตร " + c); notifyStateChanged("SPETRO", c); }
                    }
                    notifyStateChanged("AI_MELD", meld);
                    melded = true;
                    break; // restart loop with updated hand
                }
            }
        }

        // ===== AI ฝากกับกองเกิด (ถ้าเคยเกิดแล้ว) =====
        if (gameState.isHasMeldedThisTurn() || hasEverMelded) {
            aiAppendToMelds(ai);
        }

        // ===== ถ้าหยิบจากทิ้งแต่เกิดไม่ได้ — คืนไพ่ =====
        if (drewFromDiscard && !gameState.isHasMeldedThisTurn()) {
            for (Card dc : new ArrayList<>(gameState.getCardsDrawnFromDiscard())) {
                if (ai.hasCard(dc)) {
                    ai.discardCard(dc, gameState.getDiscardPile());
                    gameState.addLog(ai.getName() + " คืน " + dc + " ลงกองทิ้ง");
                }
            }
        }

        if (checkWinCondition(ai)) return;

        // ===== AI ทิ้งไพ่ =====
        Card discard = ai.chooseCardToDiscard();
        if (discard != null) {
            ai.discardCard(discard, gameState.getDiscardPile());
            gameState.addLog(ai.getName() + " ทิ้ง " + discard);
            notifyStateChanged("AI_DISCARD", discard);
        }

        if (checkWinCondition(ai)) return;
        gameState.nextTurn();
        notifyStateChanged("AI_TURN_COMPLETE", ai);
        notifyTurnChanged(gameState.getCurrentPlayer());
        if (gameState.getCurrentPlayer() instanceof ComputerPlayer) processAITurnDelayed();
    }

    /**
     * ค้นหา index ที่ดีที่สุดในกองทิ้งสำหรับ AI
     * กฎ: หยิบตั้งแต่ index ที่ต้องการ แต่ไม่หยิบใบที่ไม่ได้ใช้
     *
     * ตัวอย่าง: กองทิ้ง [A B C D] (0=เก่า, 3=ใหม่)
     * - ถ้าเกิดได้ C(idx=2) และ D(idx=3): หยิบ idx=2 (หยิบ C,D มาด้วย)
     * - ถ้าเกิดได้เฉพาะ D(idx=3): หยิบแค่ idx=3 (หยิบ D ใบเดียว)
     * - ถ้าเกิดได้ B(idx=1) และ D(idx=3): หยิบ idx=1 (B,C,D มาด้วย) C อยู่บนมือ ใช้ไม่ได้ก็ทิ้ง
     *
     * ถ้าหยิบมาแล้วมีใบที่ไม่ได้ใช้ → ใบนั้นอยู่บนมือ (ไม่ต้องคืน)
     */
    private int aiFindBestDiscardIndex(ComputerPlayer ai, DiscardPile pile, boolean hasEverMelded) {
        if (pile.isEmpty()) return -1;
        List<Card> allDiscard = pile.getAllCards();

        // หา index ต่ำสุดที่มีไพ่ที่เกิดได้
        int bestIdx = -1;
        for (int i = 0; i < allDiscard.size(); i++) {
            Card candidate = allDiscard.get(i);
            // ทดสอบด้วยไพ่ทั้งหมดตั้งแต่ i ขึ้นไป (ที่จะหยิบมาด้วย)
            List<Card> takenCards = new ArrayList<>(allDiscard.subList(i, allDiscard.size()));
            List<Card> testHand = new ArrayList<>(ai.getHand());
            testHand.addAll(takenCards);
            boolean canMeldThis = canFormMeldWith(testHand, candidate);
            if (canMeldThis) {
                bestIdx = i;
                break; // หยิบ index ต่ำสุดที่เกิดได้
            }
        }
        // ถ้าเคยเกิดแล้ว อาจหยิบแม้ไม่เกิด (เพื่อเอาไปทิ้ง/ใช้ทีหลัง)
        // แต่ให้ priority ที่ "เกิดได้" ก่อน
        if (bestIdx < 0 && hasEverMelded && !allDiscard.isEmpty()) {
            // ถ้าเคยเกิดแล้ว หยิบใบบนสุดถ้าช่วยได้
            Card top = allDiscard.get(allDiscard.size()-1);
            List<Card> testHand = new ArrayList<>(ai.getHand());
            testHand.add(top);
            // ตรวจว่าไพ่นั้นช่วยให้เกิดหรือฝากได้
            boolean useful = canFormMeldWith(testHand, top);
            if (!useful) {
                // ตรวจว่าฝากได้กับกองเกิดบนโต๊ะ
                for (CardGroup mg : gameState.getTableMeldsDirect()) {
                    if (mg.canAppendCard(top)) { useful = true; break; }
                }
            }
            if (useful) bestIdx = allDiscard.size()-1;
        }
        return bestIdx;
    }

    /**
     * หา melds จากมือ AI (ใช้ CardGroup.isValid แทน ordinal เหมือน Player)
     */
    private List<CardGroup> findMeldsForAI(ComputerPlayer ai, boolean allowFreehand) {
        List<Card> hand = ai.getHand();
        List<CardGroup> result = new ArrayList<>();

        // หา Set ก่อน
        java.util.Map<Card.Rank, List<Card>> rankMap = new java.util.LinkedHashMap<>();
        for (Card c : hand) rankMap.computeIfAbsent(c.getRank(), k -> new ArrayList<>()).add(c);
        for (List<Card> group : rankMap.values()) {
            if (group.size() >= 3) {
                int sz = Math.min(4, group.size());
                for (int s = sz; s >= 3; s--) {
                    CardGroup cg = new CardGroup(new ArrayList<>(group.subList(0, s)));
                    if (cg.isValidSet()) { result.add(cg); break; }
                }
            }
        }

        // หา Sequence
        java.util.Map<Card.Suit, List<Card>> suitMap = new java.util.LinkedHashMap<>();
        for (Card c : hand) suitMap.computeIfAbsent(c.getSuit(), k -> new ArrayList<>()).add(c);
        for (List<Card> suitCards : suitMap.values()) {
            suitCards.sort((a, b) -> a.getSortOrder() - b.getSortOrder());
            // หา subsequence ยาวที่สุด
            int start = 0;
            while (start < suitCards.size() - 2) {
                List<Card> seq = new ArrayList<>();
                seq.add(suitCards.get(start));
                for (int i = start + 1; i < suitCards.size(); i++) {
                    Card prev = suitCards.get(i-1);
                    Card curr = suitCards.get(i);
                    if (curr.getSortOrder() - prev.getSortOrder() == 1) {
                        seq.add(curr);
                    } else break;
                }
                if (seq.size() >= 3) {
                    CardGroup cg = new CardGroup(new ArrayList<>(seq));
                    if (cg.isValidSequence()) result.add(cg);
                    start += seq.size();
                } else {
                    start++;
                }
            }
        }
        return result;
    }

    /** AI ฝากไพ่กับทุกกองเกิดบนโต๊ะ */
    private void aiAppendToMelds(ComputerPlayer ai) {
        boolean appended = true;
        while (appended) {
            appended = false;
            List<CardGroup> tableMelds = gameState.getTableMeldsDirect();
            outer:
            for (int mi = 0; mi < tableMelds.size(); mi++) {
                CardGroup target = tableMelds.get(mi);
                for (Card c : new ArrayList<>(ai.getHand())) {
                    if (target.canAppendCard(c)) {
                        target.addCard(c);
                        ai.removeCardFromHand(c);
                        gameState.setHasMeldedThisTurn(true);
                        int pts = c.getDummyScore();
                        Card head = gameState.getHeadCard();
                        if (head != null && !gameState.isHeadCardClaimed() && c.equals(head)) {
                            int bonus = head.isSpetro() ? 100 : 50;
                            pts += bonus;
                            gameState.setHeadCardClaimed(true);
                        }
                        gameState.addMeldScore(ai.getName(), pts);
                        gameState.addLog(ai.getName() + " ฝาก " + c + " (+" + pts + " แต้ม)");
                        notifyStateChanged("AI_APPEND", c);
                        appended = true;
                        break outer;
                    }
                }
            }
        }
    }

    // ===== Win / End =====

    private boolean checkWinCondition(Player player) {
        if (player.isWinner() || player.getHand().isEmpty()) {
            endGame(player);
            return true;
        }
        return false;
    }

    /** ไพ่กองหมด → DECKOUT ทุกคน ไม่มี KO */
    private void endGameDeckEmpty() {
        if (gameState.getCurrentPhase() == GameState.Phase.GAME_OVER) return; // ป้องกัน double call
        gameState.addLog("⚠ DECKOUT! ไพ่กองหลักหมด จบเกม");
        gameState.setCurrentPhase(GameState.Phase.GAME_OVER);
        gameState.setDeckout(true);
        gameState.setKnockoutPlayer(null);
        // ทุกคนลบคะแนนไพ่ในมือ ไม่มี KO bonus/penalty
        for (Player p : gameState.getPlayers()) {
            int penalty = p.calculateScore();
            if (penalty > 0) {
                gameState.addMeldScore(p.getName(), -penalty);
                gameState.addLog(p.getName() + " DECKOUT ไพ่เหลือ -" + penalty + " แต้ม");
            }
            gameState.addKnockoutVictim(p.getName());
        }
        for (Player p : gameState.getPlayers()) p.addToScore(gameState.getMeldScore(p.getName()));
        Player winner = gameState.getPlayers().stream().max((a,b) -> a.getTotalScore() - b.getTotalScore()).orElse(null);
        gameState.setGameWinner(winner);
        // notify ทันที ไม่ต้องรอ
        notifyStateChanged("ROUND_OVER", winner);
        notifyGameOver(winner);
    }

    private void endGame(Player knockoutWinner) {
        if (gameState.getCurrentPhase() == GameState.Phase.GAME_OVER) return;
        gameState.setRoundWinner(knockoutWinner);
        knockoutWinner.incrementWins();
        gameState.setKnockoutPlayer(knockoutWinner.getName());
        gameState.addMeldScore(knockoutWinner.getName(), 50);
        gameState.addLog("🥊 KNOCKOUT! " + knockoutWinner.getName() + " (+50 แต้ม)");
        for (Player p : gameState.getPlayers()) {
            if (!p.getName().equals(knockoutWinner.getName())) {
                int penalty = p.calculateScore();
                gameState.addMeldScore(p.getName(), -50 - penalty);
                gameState.addKnockoutVictim(p.getName());
                gameState.addLog("  " + p.getName() + " โดน KO (-50) + ไพ่ในมือ (-" + penalty + ")");
            }
        }
        for (Player p : gameState.getPlayers()) p.addToScore(gameState.getMeldScore(p.getName()));
        gameState.setCurrentPhase(GameState.Phase.GAME_OVER);
        gameState.addLog("🎉 " + knockoutWinner.getName() + " ชนะเกม!");
        notifyStateChanged("ROUND_OVER", knockoutWinner);
        notifyGameOver(knockoutWinner);
    }


    private boolean isHumanTurn() {
        return gameState != null && gameState.getCurrentPlayer() instanceof HumanPlayer;
    }

    private HumanPlayer getHumanPlayer() {
        for (Player p : gameState.getPlayers()) if (p instanceof HumanPlayer) return (HumanPlayer) p;
        return null;
    }

    public GameState getGameState() { return gameState; }
    public GameSettings getSettings() { return settings; }
}
