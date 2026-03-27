package com.dummygame.view;

import com.dummygame.controller.GameController;
import com.dummygame.model.*;
import com.dummygame.util.CardRenderer;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class GamePanel extends BasePanel implements GameObserver {

    private GameController controller;

    private JPanel aiHandPanel;
    private JPanel playerHandPanel;
    private JPanel deckPanel;
    private JPanel discardPilePanel;
    private JPanel tableMeldsPanel;   // แบ่งช่องตามผู้เล่น

    private JButton meldBtn;
    private JButton appendMeldBtn;
    private JButton discardBtn;
    private JButton menuBtn;
    private JButton sortHandBtn;

    private JLabel phaseLabel;
    private JLabel turnLabel;
    private JLabel deckCountLabel;
    private JLabel roundLabel;
    private JLabel scoreLabel;
    private JLabel hintLabel;
    private JTextArea logArea;

    // Selection state
    private List<Card> selectedCards = new ArrayList<>();
    // Spetro overlay
    private String spetroText = null;
    private float spetroAlpha = 0f;
    private javax.swing.Timer spetroTimer;
    private Card hoveredCard = null;
    private int selectedMeldIndex = -1;
    private int hoveredDiscardIndex = -1;
    private boolean appendMode = false;
    private Card appendCard = null;

    // ===== Animation State =====
    private static final int ANIM_NONE=0, ANIM_DRAW=1, ANIM_DISCARD=2, ANIM_MELD=3, ANIM_AI=4;
    private int animType = ANIM_NONE;
    private float animProgress = 0f;
    private Card animCard = null;
    private Point animFrom = new Point(0,0), animTo = new Point(0,0);
    private javax.swing.Timer animTimer;
    private static final int ANIM_STEPS = 22;
    private int animStep = 0;
    // AI action text overlay
    private String aiActionText = null;
    private float aiActionAlpha = 0f;
    private javax.swing.Timer aiActionTimer;

    public GamePanel(GameController controller) {
        this.controller = controller;
        controller.addObserver(this);
    }

    @Override
    protected void initComponents() {
        aiHandPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (controller.getGameState() != null) drawAIHand((Graphics2D) g);
            }
        };
        playerHandPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (controller.getGameState() != null) drawPlayerHand((Graphics2D) g);
            }
        };
        deckPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (controller.getGameState() != null) drawDeck((Graphics2D) g);
            }
        };
        discardPilePanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (controller.getGameState() != null) drawDiscardPile((Graphics2D) g);
            }
        };
        tableMeldsPanel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (controller.getGameState() != null) drawTableMelds((Graphics2D) g);
                if (animType != ANIM_NONE) drawAnimation((Graphics2D) g);
            }
        };
        for (JPanel p : new JPanel[]{aiHandPanel,playerHandPanel,deckPanel,discardPilePanel,tableMeldsPanel})
            p.setOpaque(false);

        meldBtn       = createGoldButton("เกิดไพ่ (Meld)", 155, 40);
        appendMeldBtn = createGoldButton("ฝากกับกอง", 145, 40);
        discardBtn    = createRedButton("ทิ้งไพ่", 120, 40);
        menuBtn       = createGoldButton("เมนูหลัก", 115, 36);
        sortHandBtn   = createGoldButton("เรียงไพ่", 100, 36);

        phaseLabel = new JLabel("", JLabel.CENTER);
        phaseLabel.setFont(new Font("Dialog", Font.BOLD, 13));
        phaseLabel.setForeground(TEXT_GOLD);

        turnLabel = new JLabel("", JLabel.CENTER);
        turnLabel.setFont(new Font("Dialog", Font.BOLD, 13));
        turnLabel.setForeground(TEXT_WHITE);

        deckCountLabel = new JLabel("", JLabel.CENTER);
        deckCountLabel.setFont(SMALL_FONT);
        deckCountLabel.setForeground(new Color(180, 220, 180));

        roundLabel = new JLabel("", JLabel.LEFT);
        roundLabel.setFont(new Font("Dialog", Font.BOLD, 13));
        roundLabel.setForeground(TEXT_GOLD);

        scoreLabel = new JLabel("", JLabel.LEFT);
        scoreLabel.setFont(new Font("Dialog", Font.PLAIN, 11));
        scoreLabel.setForeground(new Color(200, 220, 200));

        hintLabel = new JLabel("", JLabel.CENTER);
        hintLabel.setFont(new Font("Dialog", Font.ITALIC, 11));
        hintLabel.setForeground(new Color(160, 200, 160));

        logArea = new JTextArea(5, 18);
        logArea.setEditable(false);
        logArea.setFont(new Font("Dialog", Font.PLAIN, 11));
        logArea.setBackground(new Color(8, 35, 15));
        logArea.setForeground(new Color(160, 220, 160));
        logArea.setWrapStyleWord(true);
        logArea.setLineWrap(true);
        logArea.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));

        setupMouseListeners();
        setupButtonListeners();
        setupAnimTimer();
    }

    private void setupAnimTimer() {
        animTimer = new javax.swing.Timer(20, e -> {
            animStep++;
            animProgress = (float) animStep / ANIM_STEPS;
            if (animStep >= ANIM_STEPS) {
                animType = ANIM_NONE;
                animStep = 0;
                animProgress = 0;
                animTimer.stop();
            }
            repaint();
        });
    }

    private void showAIAction(String text) {
        aiActionText = text;
        aiActionAlpha = 1f;
        if (aiActionTimer != null) aiActionTimer.stop();
        aiActionTimer = new javax.swing.Timer(40, e -> {
            aiActionAlpha -= 0.04f;
            if (aiActionAlpha <= 0f) {
                aiActionAlpha = 0f;
                aiActionText = null;
                ((javax.swing.Timer)e.getSource()).stop();
            }
            aiHandPanel.repaint();
        });
        javax.swing.Timer delay = new javax.swing.Timer(1200, e2 -> aiActionTimer.start());
        delay.setRepeats(false); delay.start();
        aiHandPanel.repaint();
    }

    private void startAnimation(int type, Card card, Point from, Point to) {
        animType = type;
        animCard = card;
        animFrom = from;
        animTo = to;
        animStep = 0;
        animProgress = 0;
        if (animTimer.isRunning()) animTimer.stop();
        animTimer.start();
    }

    @Override
    protected void setupLayout() {
        setLayout(new BorderLayout(4, 4));
        setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // NORTH: AI hand
        JPanel topWrapper = new JPanel(new BorderLayout(0, 2));
        topWrapper.setOpaque(false);
        aiHandPanel.setPreferredSize(new Dimension(800, 100));
        topWrapper.add(sectionLabel("ฝ่าย AI"), BorderLayout.NORTH);
        topWrapper.add(aiHandPanel, BorderLayout.CENTER);
        add(topWrapper, BorderLayout.NORTH);

        // CENTER
        JPanel centerWrapper = new JPanel(new BorderLayout(5, 0));
        centerWrapper.setOpaque(false);

        JPanel tableArea = new JPanel(new BorderLayout(0, 4));
        tableArea.setOpaque(false);

        // กองหลัก + กองทิ้ง
        JPanel deckRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        deckRow.setOpaque(false);
        deckPanel.setPreferredSize(new Dimension(72, 104));
        discardPilePanel.setPreferredSize(new Dimension(380, 104));
        deckRow.add(labeledPanel("กองหลัก\n(คลิกจั่ว)", deckPanel, deckCountLabel));
        deckRow.add(labeledPanel("กองทิ้ง  (คลิกไพ่เพื่อหยิบ - ต้องเกิดได้)", discardPilePanel, null));
        tableArea.add(deckRow, BorderLayout.NORTH);

        // กองเกิดแบ่งช่อง
        JPanel meldsWrapper = new JPanel(new BorderLayout(0, 2));
        meldsWrapper.setOpaque(false);
        tableMeldsPanel.setPreferredSize(new Dimension(570, 150));
        meldsWrapper.add(sectionLabel("กองเกิดบนโต๊ะ  (คลิกไพ่ → ฝากกับกอง → คลิกกอง)"), BorderLayout.NORTH);
        meldsWrapper.add(tableMeldsPanel, BorderLayout.CENTER);
        tableArea.add(meldsWrapper, BorderLayout.CENTER);
        centerWrapper.add(tableArea, BorderLayout.CENTER);

        // ขวา
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setOpaque(false);
        rightPanel.setPreferredSize(new Dimension(182, 10));

        JPanel infoBox = new JPanel(new GridLayout(4, 1, 0, 2));
        infoBox.setOpaque(false);
        infoBox.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(80,130,80),1), "สถานะ",
            TitledBorder.LEFT, TitledBorder.TOP, SMALL_FONT, TEXT_GOLD));
        infoBox.add(roundLabel); infoBox.add(deckCountLabel);
        infoBox.add(phaseLabel); infoBox.add(turnLabel);
        rightPanel.add(infoBox);
        rightPanel.add(Box.createVerticalStrut(3));

        JPanel scoreBox = new JPanel(new BorderLayout());
        scoreBox.setOpaque(false);
        scoreBox.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(80,130,80),1), "คะแนน Meld",
            TitledBorder.LEFT, TitledBorder.TOP, SMALL_FONT, TEXT_GOLD));
        scoreBox.add(scoreLabel, BorderLayout.CENTER);
        rightPanel.add(scoreBox);
        rightPanel.add(Box.createVerticalStrut(3));

        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setPreferredSize(new Dimension(178, 110));
        logScroll.setMaximumSize(new Dimension(178, 110));
        logScroll.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(60,110,60),1), "บันทึกเกม",
            TitledBorder.LEFT, TitledBorder.TOP, SMALL_FONT, new Color(160,220,160)));
        logScroll.getViewport().setBackground(new Color(8,35,15));
        rightPanel.add(logScroll);
        centerWrapper.add(rightPanel, BorderLayout.EAST);
        add(centerWrapper, BorderLayout.CENTER);

        // SOUTH
        JPanel bottomWrapper = new JPanel(new BorderLayout(0, 2));
        bottomWrapper.setOpaque(false);
        bottomWrapper.add(hintLabel, BorderLayout.NORTH);

        playerHandPanel.setPreferredSize(new Dimension(800, 115));
        JPanel handContainer = new JPanel(new BorderLayout(0, 2));
        handContainer.setOpaque(false);
        handContainer.add(sectionLabel("ไพ่ของคุณ  (คลิกเพื่อเลือก/ยกเลิก)"), BorderLayout.NORTH);
        handContainer.add(playerHandPanel, BorderLayout.CENTER);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 2));
        actionRow.setOpaque(false);
        actionRow.add(meldBtn); actionRow.add(appendMeldBtn); actionRow.add(discardBtn);

        JPanel topBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 2));
        topBtns.setOpaque(false);
        topBtns.add(sortHandBtn); topBtns.add(menuBtn);

        JPanel allActions = new JPanel(new BorderLayout());
        allActions.setOpaque(false);
        allActions.add(actionRow, BorderLayout.CENTER);
        allActions.add(topBtns, BorderLayout.EAST);
        handContainer.add(allActions, BorderLayout.SOUTH);
        bottomWrapper.add(handContainer, BorderLayout.CENTER);
        add(bottomWrapper, BorderLayout.SOUTH);
    }

    private JLabel sectionLabel(String t) {
        JLabel l = new JLabel("<html>" + t.replace("\n","<br>") + "</html>", JLabel.LEFT);
        l.setFont(new Font("Dialog", Font.BOLD, 11));
        l.setForeground(new Color(160, 255, 160));
        return l;
    }
    private JPanel labeledPanel(String title, JPanel content, JLabel extra) {
        JPanel w = new JPanel(new BorderLayout(0,2)); w.setOpaque(false);
        JLabel lbl = new JLabel("<html>"+title.replace("\n","<br>")+"</html>", JLabel.CENTER);
        lbl.setFont(SMALL_FONT); lbl.setForeground(TEXT_GOLD);
        w.add(lbl, BorderLayout.NORTH); w.add(content, BorderLayout.CENTER);
        if (extra != null) w.add(extra, BorderLayout.SOUTH);
        return w;
    }

    // ===== Small card size for table melds =====
    private static final int SM_W = 48, SM_H = 68, SM_ARC = 7;

    private void drawSmallTableCard(Graphics2D g2d, Card card, int x, int y, boolean highlight) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // shadow
        g2d.setColor(new Color(0,0,0,50));
        g2d.fillRoundRect(x+2,y+2,SM_W,SM_H,SM_ARC,SM_ARC);

        if (card == null || !card.isFaceUp()) {
            g2d.setColor(new Color(30, 90, 180));
            g2d.fillRoundRect(x,y,SM_W,SM_H,SM_ARC,SM_ARC);
        } else {
            g2d.setColor(new Color(255, 252, 245));
            g2d.fillRoundRect(x,y,SM_W,SM_H,SM_ARC,SM_ARC);
            Color tc = card.isRed() ? new Color(200,30,30) : new Color(20,20,50);
            g2d.setColor(tc);
            g2d.setFont(new Font("Dialog", Font.BOLD, 10));
            g2d.drawString(card.getRank().getSymbol(), x+3, y+12);
            g2d.setFont(new Font("Dialog", Font.PLAIN, 10));
            g2d.drawString(card.getSuit().getSymbol(), x+3, y+22);
            // center symbol
            g2d.setFont(new Font("Dialog", Font.PLAIN, 18));
            FontMetrics fm = g2d.getFontMetrics();
            String s = card.getSuit().getSymbol();
            g2d.drawString(s, x+(SM_W-fm.stringWidth(s))/2, y+SM_H/2+5);
            // rank center
            g2d.setFont(new Font("Dialog", Font.BOLD, 14));
            fm = g2d.getFontMetrics();
            String r = card.getRank().getSymbol();
            g2d.drawString(r, x+(SM_W-fm.stringWidth(r))/2, y+SM_H/2-8);
        }
        if (highlight) {
            g2d.setColor(new Color(255,220,50,80));
            g2d.fillRoundRect(x,y,SM_W,SM_H,SM_ARC,SM_ARC);
            g2d.setColor(new Color(255,220,50));
            g2d.setStroke(new BasicStroke(2f));
            g2d.drawRoundRect(x,y,SM_W,SM_H,SM_ARC,SM_ARC);
        } else {
            g2d.setColor(new Color(180,160,120));
            g2d.setStroke(new BasicStroke(1f));
            g2d.drawRoundRect(x,y,SM_W,SM_H,SM_ARC,SM_ARC);
        }
    }

    // ===== Drawing =====

    private void drawAIHand(Graphics2D g2d) {
        GameState gs = controller.getGameState();
        if (gs == null) return;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int startX = 8;
        List<Player> players = gs.getPlayers();
        for (int pi = 1; pi < players.size(); pi++) {
            Player ai = players.get(pi);
            List<Card> hand = ai.getHand();
            boolean active = ai.isMyTurn();
            g2d.setFont(new Font("Dialog", Font.BOLD, 11));
            g2d.setColor(active ? new Color(100,255,100) : new Color(140,190,140));
            int meldPts = gs.getMeldScore(ai.getName());
            g2d.drawString(ai.getName() + (active ? " ◀" : "") +
                "  (" + hand.size() + " ใบ | Meld: " + meldPts + " แต้ม)", startX, 13);
            boolean show = GameSettings.getInstance().isShowAICards();
            int overlap = Math.max(14, Math.min(38, (aiHandPanel.getWidth() - startX - 50) / Math.max(hand.size(),1)));
            for (int i = 0; i < hand.size(); i++) {
                Card c = hand.get(i);
                if (!show) c.setFaceUp(false);
                CardRenderer.drawSmallCard(g2d, c, startX + i * overlap, 18);
                if (!show) c.setFaceUp(true);
            }
            startX += Math.min(360, 20 + hand.size() * overlap + 40);
        }
        // AI action overlay
        if (aiActionText != null && aiActionAlpha > 0f) {
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, aiActionAlpha));
            int cx2 = aiHandPanel.getWidth()/2;
            int cy2 = aiHandPanel.getHeight()/2;
            // glow
            for (int gw = 6; gw > 0; gw--) {
                g2d.setFont(new Font("Dialog", Font.BOLD, 20 + gw));
                FontMetrics fm2 = g2d.getFontMetrics();
                g2d.setColor(new Color(255, 180, 50, gw * 15));
                g2d.drawString(aiActionText, cx2 - fm2.stringWidth(aiActionText)/2, cy2 + 8);
            }
            g2d.setFont(new Font("Dialog", Font.BOLD, 20));
            FontMetrics fm2 = g2d.getFontMetrics();
            g2d.setColor(new Color(255, 240, 120));
            g2d.drawString(aiActionText, cx2 - fm2.stringWidth(aiActionText)/2, cy2 + 8);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
        }
    }

    private void drawPlayerHand(Graphics2D g2d) {
        GameState gs = controller.getGameState();
        if (gs == null) return;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Player human = gs.getPlayers().stream().filter(p -> p instanceof HumanPlayer).findFirst().orElse(null);
        if (human == null) return;
        List<Card> hand = human.getHand();
        int cw = CardRenderer.CARD_WIDTH;
        int pw = playerHandPanel.getWidth();
        int spacing = hand.isEmpty() ? cw+4 : Math.max(cw+2, Math.min(cw+12, (pw-20)/hand.size()));
        for (int i = 0; i < hand.size(); i++) {
            Card card = hand.get(i);
            boolean sel = selectedCards.contains(card);
            // highlight appendCard
            boolean isAppend = appendMode && card.equals(appendCard);
            CardRenderer.drawCard(g2d, card, 10+i*spacing, sel?2:16, sel || isAppend, card.equals(hoveredCard));
        }
    }

    private void drawDeck(Graphics2D g2d) {
        GameState gs = controller.getGameState();
        if (gs == null) return;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean canDraw = gs.getCurrentPhase() == GameState.Phase.PLAYER_DRAW
            && gs.getCurrentPlayer() instanceof HumanPlayer
            && !gs.isDrawnFromDeck() && !gs.isDrawnFromDiscard();
        if (!gs.getDeck().isEmpty()) {
            CardRenderer.drawCard(g2d, null, 2, 2);
            if (canDraw) {
                g2d.setColor(new Color(100,255,100,60));
                g2d.fillRoundRect(2,2,CardRenderer.CARD_WIDTH,CardRenderer.CARD_HEIGHT,10,10);
                g2d.setColor(new Color(100,255,100));
                g2d.setStroke(new BasicStroke(2f));
                g2d.drawRoundRect(2,2,CardRenderer.CARD_WIDTH,CardRenderer.CARD_HEIGHT,10,10);
            }
        } else {
            g2d.setColor(new Color(50,50,50,100));
            g2d.fillRoundRect(2,2,CardRenderer.CARD_WIDTH,CardRenderer.CARD_HEIGHT,10,10);
            g2d.setFont(new Font("Dialog",Font.BOLD,12));
            g2d.setColor(new Color(140,140,140));
            g2d.drawString("หมด",12,52);
        }
    }

    private void drawDiscardPile(Graphics2D g2d) {
        GameState gs = controller.getGameState();
        if (gs == null) return;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        List<Card> allCards = gs.getDiscardPile().getAllCards();
        int pw = discardPilePanel.getWidth();
        if (allCards.isEmpty()) {
            g2d.setColor(new Color(40,40,40,80));
            g2d.fillRoundRect(4,2,72,CardRenderer.CARD_HEIGHT,10,10);
            g2d.setFont(new Font("Dialog",Font.PLAIN,11));
            g2d.setColor(new Color(110,110,110));
            g2d.drawString("ว่าง",20,50);
            return;
        }
        int cw = CardRenderer.CARD_WIDTH;
        int overlap = allCards.size()<=1 ? cw+4 : Math.max(12, Math.min(cw-2,(pw-16)/allCards.size()));
        boolean isDrawPhase = gs.getCurrentPhase()==GameState.Phase.PLAYER_DRAW
            && gs.getCurrentPlayer() instanceof HumanPlayer
            && !gs.isDrawnFromDeck() && !gs.isDrawnFromDiscard();
        for (int i = 0; i < allCards.size(); i++) {
            Card c = allCards.get(i); c.setFaceUp(true);
            int cx = 4+i*overlap;
            CardRenderer.drawCard(g2d,c,cx,2);
            if (isDrawPhase && i==hoveredDiscardIndex) {
                g2d.setColor(new Color(200,255,200,70));
                g2d.fillRoundRect(cx,2,cw,CardRenderer.CARD_HEIGHT,10,10);
                g2d.setColor(new Color(100,255,100,180));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(cx,2,cw,CardRenderer.CARD_HEIGHT,10,10);
            }
        }
        // กรอบใบล่าสุด
        int lastX = 4+(allCards.size()-1)*overlap;
        g2d.setColor(new Color(255,220,50,200));
        g2d.setStroke(new BasicStroke(2f));
        g2d.drawRoundRect(lastX,2,cw,CardRenderer.CARD_HEIGHT,10,10);
    }

    /**
     * วาดกองเกิดแบ่งช่องตามจำนวนผู้เล่น
     * แต่ละช่องมีชื่อผู้เล่นและกองเกิดของคนนั้น
     */
    private void drawTableMelds(Graphics2D g2d) {
        GameState gs = controller.getGameState();
        if (gs == null) return;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        List<Player> players = gs.getPlayers();
        int numPlayers = players.size();
        int panelW = tableMeldsPanel.getWidth();
        int panelH = tableMeldsPanel.getHeight();
        int colW = panelW / numPlayers;

        // flat list สำหรับ index จริง
        List<CardGroup> flatMelds = gs.getTableMelds();
        Map<String, List<CardGroup>> byOwner = new LinkedHashMap<>();
        for (Player p : players) byOwner.put(p.getName(), new ArrayList<>());
        for (CardGroup cg : flatMelds) {
            String owner = cg.getOwnerName() != null ? cg.getOwnerName() : players.get(0).getName();
            byOwner.computeIfAbsent(owner, k -> new ArrayList<>()).add(cg);
        }
        for (int pi = 0; pi < players.size(); pi++) {
            Player p = players.get(pi);
            int colX = pi * colW;
            boolean isCurrentPlayer = p.isMyTurn();

            // วาด border ช่อง
            g2d.setColor(isCurrentPlayer ? new Color(80,180,80,120) : new Color(40,80,40,80));
            g2d.setStroke(new BasicStroke(isCurrentPlayer ? 2f : 1f));
            g2d.drawRoundRect(colX+2, 2, colW-4, panelH-4, 8, 8);

            // ชื่อผู้เล่น
            g2d.setFont(new Font("Dialog", Font.BOLD, 10));
            g2d.setColor(isCurrentPlayer ? new Color(100,255,100) : new Color(180,220,180));
            String label = p.getName() + (isCurrentPlayer ? " ◀" : "");
            g2d.drawString(label, colX+6, 16);

            // คะแนน meld
            g2d.setFont(new Font("Dialog", Font.PLAIN, 9));
            g2d.setColor(TEXT_GOLD);
            g2d.drawString("Meld: " + gs.getMeldScore(p.getName()) + " แต้ม", colX+6, 26);

            // วาดไพ่กอง
            List<CardGroup> melds = byOwner.getOrDefault(p.getName(), new ArrayList<>());
            int mx = colX + 4;
            int my = 30;
            int rowH = SM_H + 14;

            int globalMeldIdx = 0;
            for (CardGroup group : melds) {
                List<Card> cards = group.getCards();
                int groupW = cards.size() * (SM_W - 6) + 6 + 4;
                if (mx + groupW > colX + colW - 2) {
                    mx = colX + 4;
                    my += rowH;
                }
                boolean isSel = (globalMeldIdx == selectedMeldIndex);
                boolean canApp = appendMode && appendCard != null && group.canAppendCard(appendCard);

                // background กอง
                if (isSel) {
                    g2d.setColor(new Color(255,220,50,60));
                    g2d.fillRoundRect(mx-2, my-1, groupW+4, SM_H+3, 5, 5);
                    g2d.setColor(new Color(255,220,50));
                    g2d.setStroke(new BasicStroke(2f));
                    g2d.drawRoundRect(mx-2, my-1, groupW+4, SM_H+3, 5, 5);
                } else if (canApp) {
                    g2d.setColor(new Color(80,255,120,60));
                    g2d.fillRoundRect(mx-2, my-1, groupW+4, SM_H+4, 5, 5);
                    g2d.setColor(new Color(80,255,120));
                    g2d.setStroke(new BasicStroke(2.5f));
                    g2d.drawRoundRect(mx-2, my-1, groupW+4, SM_H+4, 5, 5);
                    // ป้าย
                    g2d.setFont(new Font("Dialog",Font.BOLD,8));
                    g2d.setColor(new Color(80,255,120));
                    g2d.drawString("ฝากได้", mx, my-3);
                } else if (appendMode) {
                    g2d.setColor(new Color(150,30,30,50));
                    g2d.fillRoundRect(mx-2, my-1, groupW+4, SM_H+3, 5, 5);
                    g2d.setColor(new Color(150,30,30,120));
                    g2d.setStroke(new BasicStroke(1f));
                    g2d.drawRoundRect(mx-2, my-1, groupW+4, SM_H+3, 5, 5);
                }

                // วาดไพ่เล็ก
                for (int ci = 0; ci < cards.size(); ci++) {
                    Card c = cards.get(ci); c.setFaceUp(true);
                    drawSmallTableCard(g2d, c, mx + ci*(SM_W-6), my, false);
                }

                // ป้าย type
                g2d.setFont(new Font("Dialog",Font.PLAIN,8));
                g2d.setColor(new Color(160,200,160));
                g2d.drawString(group.getType() == CardGroup.GroupType.SEQUENCE ? "เรียง" : "ตอง",
                    mx, my + SM_H + 10);

                mx += groupW + 6;
                globalMeldIdx++;
            }

            // เส้นแบ่งช่อง (ไม่วาดหลังช่องสุดท้าย)
            if (pi < players.size()-1) {
                g2d.setColor(new Color(60,120,60,80));
                g2d.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{4,4}, 0));
                g2d.drawLine(colX+colW, 4, colX+colW, panelH-4);
            }
        }
    }

    /** วาด animation ไพ่เคลื่อนที่ พร้อม arc, scale, glow */
    private void drawAnimation(Graphics2D g2d) {
        if (animType == ANIM_NONE || animCard == null) return;
        float raw = animProgress;
        // cubic ease-in-out
        float t = raw < 0.5f ? 4*raw*raw*raw : 1 - (float)Math.pow(-2*raw+2,3)/2;

        int x = (int)(animFrom.x + (animTo.x - animFrom.x) * t);
        int y = (int)(animFrom.y + (animTo.y - animFrom.y) * t);

        // arc โค้ง ยิ่งระยะทางไกล ยิ่ง arc สูง
        int dist = (int)Math.sqrt(Math.pow(animTo.x-animFrom.x,2)+Math.pow(animTo.y-animFrom.y,2));
        double arcH = Math.min(120, dist * 0.4);
        y += (int)(-arcH * Math.sin(Math.PI * raw));

        // rotate เล็กน้อยขณะบิน
        double rotation = (animType == ANIM_DISCARD ? 0.15 : -0.1) * Math.sin(Math.PI * raw);

        // scale
        float scale = 1.0f + 0.12f * (float)Math.sin(Math.PI * raw);

        // alpha
        float alpha = raw < 0.08f ? raw/0.08f : (raw > 0.92f ? (1f-raw)/0.08f : 1f);

        AffineTransform oldT = g2d.getTransform();
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        // glow effect
        if (animType == ANIM_MELD) {
            float glowA = alpha * 0.5f * (float)Math.sin(Math.PI * raw);
            g2d.setColor(new Color(255, 220, 80, (int)(glowA * 180)));
            g2d.fillOval(x - 10, y - 10, CardRenderer.CARD_WIDTH + 20, CardRenderer.CARD_HEIGHT + 20);
        }

        g2d.translate(x + CardRenderer.CARD_WIDTH/2.0, y + CardRenderer.CARD_HEIGHT/2.0);
        g2d.rotate(rotation);
        g2d.scale(scale, scale);
        g2d.translate(-CardRenderer.CARD_WIDTH/2.0, -CardRenderer.CARD_HEIGHT/2.0);

        CardRenderer.drawCard(g2d, animCard, 0, 0);

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
        g2d.setTransform(oldT);

        // AI action overlay ใน aiHandPanel coordinate
        if (aiActionText != null && aiActionAlpha > 0f) {
            // วาดใน global panel space
        }
    }

    // ===== Mouse =====

    private void setupMouseListeners() {
        playerHandPanel.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { handleHandClick(e.getX(), e.getY()); }
        });
        playerHandPanel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) { handleHandHover(e.getX(), e.getY()); }
        });

        deckPanel.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (controller.humanDrawFromDeck()) {
                    // animation จากกอง → มือ
                    Point deckPos = SwingUtilities.convertPoint(deckPanel, new Point(2,2), tableMeldsPanel);
                    Point handPos = new Point(tableMeldsPanel.getWidth()/2, tableMeldsPanel.getHeight()+20);
                    selectedCards.clear();
                    refreshUI();
                    // เล่น animation หลัง draw
                    GameState gs = controller.getGameState();
                    if (gs != null) {
                        Player h = gs.getPlayers().stream().filter(p->p instanceof HumanPlayer).findFirst().orElse(null);
                        if (h != null && !h.getHand().isEmpty()) {
                            Card drawn = h.getHand().get(h.getHand().size()-1);
                            drawn.setFaceUp(false);
                            startAnimation(ANIM_DRAW, drawn, deckPos, handPos);
                            javax.swing.Timer delay = new javax.swing.Timer(500, ev -> {
                                drawn.setFaceUp(true);
                                playerHandPanel.repaint();
                            });
                            delay.setRepeats(false); delay.start();
                        }
                    }
                } else showHint("ไม่สามารถจั่วได้ตอนนี้");
            }
        });
        deckPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        discardPilePanel.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { handleDiscardClick(e.getX(), e.getY()); }
            @Override public void mouseExited(MouseEvent e) { hoveredDiscardIndex=-1; discardPilePanel.repaint(); }
        });
        discardPilePanel.addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) { handleDiscardHover(e.getX(),e.getY()); }
        });
        discardPilePanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        tableMeldsPanel.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { handleMeldClick(e.getX(), e.getY()); }
        });
        tableMeldsPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void handleHandClick(int mx, int my) {
        GameState gs = controller.getGameState();
        if (gs == null) return;
        Player human = gs.getPlayers().stream().filter(p->p instanceof HumanPlayer).findFirst().orElse(null);
        if (human == null) return;
        List<Card> hand = human.getHand();
        int cw = CardRenderer.CARD_WIDTH;
        int spacing = hand.isEmpty()?cw+4:Math.max(cw+2,Math.min(cw+12,(playerHandPanel.getWidth()-20)/hand.size()));
        for (int i = hand.size()-1; i >= 0; i--) {
            Card card = hand.get(i);
            boolean sel = selectedCards.contains(card);
            int cx=10+i*spacing, cy=sel?2:16;
            if (mx>=cx && mx<=cx+cw && my>=cy && my<=cy+CardRenderer.CARD_HEIGHT) {
                if (sel) selectedCards.remove(card); else selectedCards.add(card);
                playerHandPanel.repaint(); return;
            }
        }
    }

    private void handleHandHover(int mx, int my) {
        GameState gs = controller.getGameState();
        if (gs == null) return;
        Player human = gs.getPlayers().stream().filter(p->p instanceof HumanPlayer).findFirst().orElse(null);
        if (human == null) return;
        List<Card> hand = human.getHand();
        int cw = CardRenderer.CARD_WIDTH;
        int spacing = hand.isEmpty()?cw+4:Math.max(cw+2,Math.min(cw+12,(playerHandPanel.getWidth()-20)/hand.size()));
        Card prev = hoveredCard; hoveredCard = null;
        for (int i = hand.size()-1; i >= 0; i--) {
            Card card = hand.get(i);
            boolean sel = selectedCards.contains(card);
            int cx=10+i*spacing, cy=sel?2:16;
            if (mx>=cx&&mx<=cx+cw&&my>=cy&&my<=cy+CardRenderer.CARD_HEIGHT) { hoveredCard=card; break; }
        }
        if (hoveredCard!=prev) playerHandPanel.repaint();
    }

    private void handleDiscardHover(int mx, int my) {
        GameState gs = controller.getGameState();
        if (gs == null) return;
        List<Card> allCards = gs.getDiscardPile().getAllCards();
        if (allCards.isEmpty()) return;
        int pw = discardPilePanel.getWidth();
        int overlap = allCards.size()<=1?CardRenderer.CARD_WIDTH+4:Math.max(12,Math.min(CardRenderer.CARD_WIDTH-2,(pw-16)/allCards.size()));
        int prev = hoveredDiscardIndex; hoveredDiscardIndex = -1;
        for (int i = allCards.size()-1; i >= 0; i--) {
            int cx = 4+i*overlap;
            if (mx>=cx&&mx<=cx+CardRenderer.CARD_WIDTH&&my>=2&&my<=2+CardRenderer.CARD_HEIGHT) {
                hoveredDiscardIndex=i; break;
            }
        }
        if (hoveredDiscardIndex!=prev) discardPilePanel.repaint();
    }

    private void handleDiscardClick(int mx, int my) {
        GameState gs = controller.getGameState();
        if (gs == null) return;
        List<Card> allCards = gs.getDiscardPile().getAllCards();
        if (allCards.isEmpty()) return;
        int pw = discardPilePanel.getWidth();
        int overlap = allCards.size()<=1?CardRenderer.CARD_WIDTH+4:Math.max(12,Math.min(CardRenderer.CARD_WIDTH-2,(pw-16)/allCards.size()));
        for (int i = allCards.size()-1; i >= 0; i--) {
            int cx = 4+i*overlap;
            if (mx>=cx&&mx<=cx+CardRenderer.CARD_WIDTH&&my>=2&&my<=2+CardRenderer.CARD_HEIGHT) {
                // animate
                Point discardPos = SwingUtilities.convertPoint(discardPilePanel, new Point(cx,2), tableMeldsPanel);
                boolean ok = controller.humanDrawFromDiscard(i);
                if (ok) {
                    selectedCards.clear(); hoveredDiscardIndex=-1;
                    // play animation
                    Card drawn = allCards.get(i);
                    Point handPos = new Point(tableMeldsPanel.getWidth()/2, tableMeldsPanel.getHeight()+30);
                    startAnimation(ANIM_DRAW, drawn, discardPos, handPos);
                    refreshUI();
                } else {
                    showHint("หยิบจากกองทิ้งไม่ได้ — ต้องเกิดได้ด้วยไพ่ที่หยิบ");
                }
                return;
            }
        }
    }

    private void handleMeldClick(int mx, int my) {
        GameState gs = controller.getGameState();
        if (gs == null) return;
        List<Player> players = gs.getPlayers();
        int numPlayers = players.size();
        int panelW = tableMeldsPanel.getWidth();
        int colW = panelW / numPlayers;

        // สร้าง byOwner เหมือน drawTableMelds
        Map<String, List<CardGroup>> byOwner = new LinkedHashMap<>();
        for (Player p : players) byOwner.put(p.getName(), new ArrayList<>());
        List<CardGroup> flatMelds = gs.getTableMelds(); // flat list ใช้สำหรับ index จริง
        for (CardGroup cg : flatMelds) {
            String owner = cg.getOwnerName() != null ? cg.getOwnerName() : players.get(0).getName();
            byOwner.computeIfAbsent(owner, k -> new ArrayList<>()).add(cg);
        }

        for (int pi = 0; pi < players.size(); pi++) {
            Player p = players.get(pi);
            int colX = pi * colW;
            int mx2 = colX+4, my2 = 30;
            int rowH = SM_H+14;
            List<CardGroup> melds = byOwner.getOrDefault(p.getName(), new ArrayList<>());
            for (CardGroup group : melds) {
                int groupW = group.size()*(SM_W-6)+6+4;
                if (mx2+groupW > colX+colW-2) { mx2=colX+4; my2+=rowH; }
                if (mx>=mx2-2&&mx<=mx2+groupW+2&&my>=my2-1&&my<=my2+SM_H+4) {
                    // หา index จริงจาก flat list
                    int realIdx = flatMelds.indexOf(group);
                    if (appendMode && appendCard!=null) {
                        boolean ok = controller.humanAppendToMeld(appendCard, realIdx);
                        if (ok) {
                            showHint("ฝาก " + appendCard + " สำเร็จ!");
                            selectedCards.clear(); selectedMeldIndex=-1;
                            appendMode=false; appendCard=null;
                            appendMeldBtn.setText("ฝากกับกอง");
                            refreshUI();
                        } else {
                            showHint("ฝากไม่ได้! ไพ่ไม่สามารถต่อกองนี้ได้");
                        }
                        return;
                    }
                    selectedMeldIndex = (selectedMeldIndex==realIdx)?-1:realIdx;
                    tableMeldsPanel.repaint(); return;
                }
                mx2+=groupW+6;
            }
        }
        selectedMeldIndex=-1;
        tableMeldsPanel.repaint();
    }

    private void showHint(String msg) {
        hintLabel.setText(msg);
        javax.swing.Timer t = new javax.swing.Timer(3000, e -> hintLabel.setText(""));
        t.setRepeats(false); t.start();
    }

    // ===== Buttons =====

    private void setupButtonListeners() {
        meldBtn.addActionListener(e -> {
            if (selectedCards.size() < 3) {
                JOptionPane.showMessageDialog(this,
                    "<html><b>กฎการเกิด:</b><br>"
                    +"• เลือกไพ่อย่างน้อย 3 ใบ<br>"
                    +"• Sequence: ดอกเดียวกัน เรียงติดกัน (Q K A ได้, A 2 3 ไม่ได้)<br>"
                    +"• Set: หน้าเดียวกัน ต่างดอก 3-4 ใบ<br><br>"
                    +"<b>หมายเหตุ:</b> การเกิดครั้งแรกต้องจั่วจากกองทิ้งก่อน<br>"
                    +"และต้องใช้ไพ่ที่หยิบมาในการเกิดด้วย</html>",
                    "กฎ Meld", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            boolean ok = controller.humanMeldCards(new ArrayList<>(selectedCards));
            if (!ok) {
                GameState gs = controller.getGameState();
                String msg = "ไพ่ที่เลือกไม่ครบเงื่อนไข!";
                if (gs!=null&&!gs.isHasMeldedThisTurn()&&!gs.isDrawnFromDiscard())
                    msg = "การเกิดครั้งแรกต้องจั่วจากกองทิ้งก่อน!";
                else if (gs!=null&&!gs.isHasMeldedThisTurn()&&gs.isDrawnFromDiscard())
                    msg = "ต้องใช้ไพ่ที่หยิบจากกองทิ้งในการเกิดครั้งแรกด้วย!";
                showHint(msg);
            } else {
                // animate meld
                if (!selectedCards.isEmpty()) {
                    Point handPos = new Point(playerHandPanel.getWidth()/2, 0);
                    Point meldPos = new Point(tableMeldsPanel.getWidth()/2, tableMeldsPanel.getHeight()/2);
                    startAnimation(ANIM_MELD, selectedCards.get(0), handPos, meldPos);
                }
                selectedCards.clear(); selectedMeldIndex=-1; refreshUI();
            }
        });

        appendMeldBtn.addActionListener(e -> {
            if (selectedCards.size()==1 && appendMode && appendCard!=null && appendCard.equals(selectedCards.get(0))) {
                appendMode=false; appendCard=null;
                appendMeldBtn.setText("ฝากกับกอง");
                showHint("ยกเลิกการฝาก"); tableMeldsPanel.repaint(); return;
            }
            if (selectedCards.size()!=1) {
                if (appendMode) { appendMode=false; appendCard=null; appendMeldBtn.setText("ฝากกับกอง"); showHint("ยกเลิก"); tableMeldsPanel.repaint(); return; }
                showHint("เลือกไพ่ 1 ใบก่อน แล้วกด 'ฝากกับกอง'"); return;
            }
            appendMode=true; appendCard=selectedCards.get(0);
            appendMeldBtn.setText("✕ ยกเลิกฝาก");
            showHint("คลิกกองเกิดที่ต้องการฝาก " + appendCard + " (สีเขียว=ฝากได้)");
            tableMeldsPanel.repaint();
        });

        discardBtn.addActionListener(e -> {
            if (selectedCards.size()!=1) { showHint("เลือกไพ่ 1 ใบที่ต้องการทิ้ง"); return; }
            Card toDiscard = selectedCards.get(0);
            // animate
            GameState gs = controller.getGameState();
            if (gs!=null) {
                int idx = -1;
                Player h = gs.getPlayers().stream().filter(p->p instanceof HumanPlayer).findFirst().orElse(null);
                if (h!=null) {
                    List<Card> hand = h.getHand();
                    int cw = CardRenderer.CARD_WIDTH;
                    int spacing = hand.isEmpty()?cw+4:Math.max(cw+2,Math.min(cw+12,(playerHandPanel.getWidth()-20)/hand.size()));
                    idx = hand.indexOf(toDiscard);
                    if (idx>=0) {
                        Point from = SwingUtilities.convertPoint(playerHandPanel, new Point(10+idx*spacing, 16), tableMeldsPanel);
                        Point to = SwingUtilities.convertPoint(discardPilePanel, new Point(discardPilePanel.getWidth()-CardRenderer.CARD_WIDTH/2, 10), tableMeldsPanel);
                        startAnimation(ANIM_DISCARD, toDiscard, from, to);
                    }
                }
            }
            boolean ok = controller.humanDiscardCard(toDiscard);
            if (!ok) showHint("ยังจั่วไพ่ไม่ครบ หรือไม่ใช่ตาของคุณ");
            else { selectedCards.clear(); selectedMeldIndex=-1; appendMode=false; appendCard=null; appendMeldBtn.setText("ฝากกับกอง"); refreshUI(); }
        });

        // Sort - ทำได้ตลอดเวลา
        sortHandBtn.addActionListener(e -> {
            controller.sortHumanHand();
            selectedCards.clear();
            playerHandPanel.repaint();
        });
    }

    // ===== GameObserver =====

    @Override
    public void onGameStateChanged(String event, Object data) {
        SwingUtilities.invokeLater(() -> {
            refreshUI();
            if ("ROUND_OVER".equals(event) && data instanceof Player) showRoundResult((Player) data);
            if ("SPETRO".equals(event)) showSpetroOverlay();
            if ("AI_DRAW_DECK".equals(event)) showAIAction("จั่วจากกองหลัก");
            if ("AI_DRAW_DISCARD".equals(event)) showAIAction("หยิบจากกองทิ้ง");
            if ("AI_MELD".equals(event) && data instanceof CardGroup) {
                CardGroup g = (CardGroup) data;
                showAIAction("เกิด " + g.getType().getDisplayName() + "! (" + g.size() + " ใบ)");
                // AI meld animation
                Point from = new Point(aiHandPanel.getWidth()/2, aiHandPanel.getHeight());
                Point to = new Point(tableMeldsPanel.getWidth()/2, tableMeldsPanel.getHeight()/2);
                Point fromInTable = SwingUtilities.convertPoint(aiHandPanel, from, tableMeldsPanel);
                if (!g.getCards().isEmpty()) startAnimation(ANIM_MELD, g.getCards().get(0), fromInTable, to);
            }
            if ("AI_DISCARD".equals(event) && data instanceof Card) {
                showAIAction("ทิ้ง " + data);
                // AI discard animation
                Point from = new Point(aiHandPanel.getWidth()/2, aiHandPanel.getHeight());
                Point to = SwingUtilities.convertPoint(discardPilePanel, new Point(discardPilePanel.getWidth()/2, 10), tableMeldsPanel);
                Point fromInTable = SwingUtilities.convertPoint(aiHandPanel, from, tableMeldsPanel);
                startAnimation(ANIM_DISCARD, (Card)data, fromInTable, to);
            }
        });
    }

    private void showSpetroOverlay() {
        spetroText = "⚡ สเปโตร! ⚡";
        spetroAlpha = 1f;
        if (spetroTimer != null) spetroTimer.stop();
        spetroTimer = new javax.swing.Timer(40, e -> {
            spetroAlpha -= 0.025f;
            if (spetroAlpha <= 0f) {
                spetroAlpha = 0f;
                spetroText = null;
                ((javax.swing.Timer)e.getSource()).stop();
            }
            repaint();
        });
        // Delay fade-out ให้อยู่ 2 วินาทีก่อน
        javax.swing.Timer delay = new javax.swing.Timer(2000, e2 -> spetroTimer.start());
        delay.setRepeats(false); delay.start();
        repaint();
    }

    @Override
    public void onTurnChanged(Player currentPlayer) {
        SwingUtilities.invokeLater(() -> {
            if (currentPlayer!=null) turnLabel.setText("ตาของ: "+currentPlayer.getName());
            refreshUI();
        });
    }

    @Override
    public void onGameOver(Player winner) {
        // ไม่แสดง popup — MainFrame จะ redirect ไป ResultPanel อัตโนมัติ
        SwingUtilities.invokeLater(this::refreshUI);
    }

    private void showRoundResult(Player winner) {
        // ไม่แสดง popup ตรงนี้แล้ว — MainFrame จะ redirect ไป ResultPanel
    }

    public void refreshUI() {
        GameState gs = controller.getGameState();
        if (gs==null) return;

        roundLabel.setText("ไพ่กองหลัก: "+gs.getDeck().size()+" ใบ");
        deckCountLabel.setText("กองทิ้ง: "+gs.getDiscardPile().size()+" ใบ");
        phaseLabel.setText(gs.getCurrentPhase().getDisplayName());
        Player cur = gs.getCurrentPlayer();
        if (cur!=null) turnLabel.setText("ตาของ: "+cur.getName());

        StringBuilder sc = new StringBuilder("<html>");
        for (Player p : gs.getPlayers())
            sc.append(p.getName()).append(": <b>").append(gs.getMeldScore(p.getName())).append("</b> แต้ม<br>");
        sc.append("</html>");
        scoreLabel.setText(sc.toString());

        boolean isHuman = cur instanceof HumanPlayer;
        GameState.Phase phase = gs.getCurrentPhase();

        if (isHuman) {
            if (phase==GameState.Phase.PLAYER_DRAW)
                hintLabel.setText("คลิกกองหลัก หรือคลิกไพ่ในกองทิ้งเพื่อจั่ว (กองทิ้งต้องเกิดได้)");
            else if (phase==GameState.Phase.PLAYER_MELD_DISCARD) {
                if (!gs.isHasMeldedThisTurn()&&gs.isDrawnFromDiscard())
                    hintLabel.setText("เลือกไพ่ กดเกิด หรือกดทิ้งไพ่เพื่อจบเทิร์น");
                else if (gs.isHasMeldedThisTurn())
                    hintLabel.setText("เกิดเพิ่ม/ฝากได้เรื่อยๆ กด 'ทิ้งไพ่' เมื่อพร้อม");
                else hintLabel.setText("กด 'ทิ้งไพ่' เพื่อจบเทิร์น");
            }
        } else hintLabel.setText("");

        boolean isMeld = phase==GameState.Phase.PLAYER_MELD_DISCARD;
        meldBtn.setEnabled(isHuman&&isMeld);
        appendMeldBtn.setEnabled(isHuman&&isMeld&&!gs.getTableMelds().isEmpty());
        discardBtn.setEnabled(isHuman&&isMeld);
        // sortHandBtn ไม่ต้องเช็ก - กดได้ตลอด

        if (!isHuman||!isMeld) {
            appendMode=false; appendCard=null; appendMeldBtn.setText("ฝากกับกอง");
        }

        List<String> logs = gs.getGameLog();
        if (!logs.isEmpty()) {
            int start = Math.max(0, logs.size()-40);
            StringBuilder lb = new StringBuilder();
            for (int i=start; i<logs.size(); i++) lb.append(logs.get(i)).append("\n");
            logArea.setText(lb.toString());
            logArea.setCaretPosition(logArea.getDocument().getLength());
        }

        aiHandPanel.repaint();
        playerHandPanel.repaint();
        deckPanel.repaint();
        discardPilePanel.repaint();
        tableMeldsPanel.repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        GradientPaint bg = new GradientPaint(0,0,BG_DARK,getWidth(),getHeight(),new Color(8,45,22));
        g2d.setPaint(bg);
        g2d.fillRect(0,0,getWidth(),getHeight());
        g2d.dispose();
        super.paintComponent(g);
    }

    /** วาด Spetro overlay บนสุด — เรียกจาก paintChildren */
    private void paintSpetroOverlay(Graphics g) {
        if (spetroText == null || spetroAlpha <= 0f) return;
        Graphics2D og = (Graphics2D) g.create();
        og.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        og.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int W = getWidth(), H = getHeight();
        int cx = W / 2, cy = H / 2;

        // dim background
        og.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, spetroAlpha * 0.65f));
        og.setColor(new Color(0, 0, 0));
        og.fillRect(0, 0, W, H);

        og.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, spetroAlpha));

        // outer burst rays
        og.setStroke(new java.awt.BasicStroke(3f));
        int numRays = 12;
        for (int i = 0; i < numRays; i++) {
            double angle = Math.PI * 2 * i / numRays;
            float rayAlpha = 0.3f + 0.4f * (float)Math.sin(System.currentTimeMillis()/200.0 + i);
            og.setColor(new Color(255, 200, 50, (int)(spetroAlpha * rayAlpha * 200)));
            int r1 = 90, r2 = 180;
            int x1 = cx + (int)(r1 * Math.cos(angle)), y1 = cy + (int)(r1 * Math.sin(angle));
            int x2 = cx + (int)(r2 * Math.cos(angle)), y2 = cy + (int)(r2 * Math.sin(angle));
            og.drawLine(x1, y1, x2, y2);
        }

        // gold glow rings
        for (int r = 80; r > 0; r -= 12) {
            float a = (float)r / 80f;
            og.setColor(new Color(255, 180, 30, (int)(spetroAlpha * a * 100)));
            og.fillOval(cx - r, cy - r - 20, r*2, r*2);
        }

        // main text with multi-layer glow
        String mainText = "⚡ สเปโตร! ⚡";
        String subText = "SPETRO";
        // outer glow (red)
        for (int gw = 20; gw > 0; gw -= 2) {
            og.setFont(new Font("Dialog", Font.BOLD, 80));
            FontMetrics fm = og.getFontMetrics();
            og.setColor(new Color(220, 20, 20, (int)(spetroAlpha * (float)gw / 20f * 120)));
            og.drawString(mainText, cx - fm.stringWidth(mainText)/2 + gw/2, cy + 20 + gw/2);
            og.drawString(mainText, cx - fm.stringWidth(mainText)/2 - gw/2, cy + 20 - gw/2);
        }
        // mid glow (orange)
        for (int gw = 12; gw > 0; gw -= 3) {
            og.setFont(new Font("Dialog", Font.BOLD, 80));
            FontMetrics fm = og.getFontMetrics();
            og.setColor(new Color(255, 120, 0, (int)(spetroAlpha * (float)gw / 12f * 160)));
            og.drawString(mainText, cx - fm.stringWidth(mainText)/2, cy + 20);
        }
        // sharp text (gold-white)
        og.setFont(new Font("Dialog", Font.BOLD, 80));
        FontMetrics fm = og.getFontMetrics();
        GradientPaint textGrad = new GradientPaint(0, cy-40, new Color(255,255,200), 0, cy+30, new Color(255,200,20));
        og.setPaint(textGrad);
        og.drawString(mainText, cx - fm.stringWidth(mainText)/2, cy + 20);

        // subtext
        og.setFont(new Font("Dialog", Font.BOLD, 26));
        fm = og.getFontMetrics();
        og.setColor(new Color(255, 230, 100, (int)(spetroAlpha * 200)));
        og.drawString(subText, cx - fm.stringWidth(subText)/2, cy + 58);

        // particle sparks
        java.util.Random rnd = new java.util.Random(42);
        for (int i = 0; i < 20; i++) {
            float angle2 = (float)(rnd.nextDouble() * Math.PI * 2);
            float dist = 60 + rnd.nextInt(80);
            int px = cx + (int)(dist * Math.cos(angle2));
            int py = cy + (int)(dist * Math.sin(angle2));
            int sz = 2 + rnd.nextInt(5);
            og.setColor(new Color(255, 220, 80, (int)(spetroAlpha * (0.5f + 0.5f * rnd.nextFloat()) * 200)));
            og.fillOval(px - sz/2, py - sz/2, sz, sz);
        }

        og.dispose();
    }

    @Override
    protected void paintChildren(Graphics g) {
        super.paintChildren(g);
        // วาด overlay บนสุด หลังจาก child components ทั้งหมด
        paintSpetroOverlay(g);
    }

    public void addMenuListener(ActionListener l) { menuBtn.addActionListener(l); }
}
