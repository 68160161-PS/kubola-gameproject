package com.dummygame.view;

import com.dummygame.model.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.geom.*;
import java.util.List;

/**
 * ResultPanel: หน้าแสดงผลจบเกม พร้อม animation KNOCKOUT
 */
public class ResultPanel extends BasePanel {

    private JButton playAgainBtn;
    private JButton menuBtn;

    private List<Player> rankedPlayers;
    private String knockoutPlayer;
    private List<String> knockoutVictims;
    private List<String> spetroEvents;
    private boolean isDeckout;

    // Animation
    private float animProgress = 0f;
    private javax.swing.Timer animTimer;
    private boolean knockoutAnimDone = false;

    public ResultPanel() {
        super();
    }

    public void setResults(List<Player> rankedByScore, String knockoutPlayer,
                           List<String> victims, List<String> spetroEvents, boolean deckout) {
        this.rankedPlayers = rankedByScore;
        this.knockoutPlayer = knockoutPlayer;
        this.knockoutVictims = victims != null ? victims : new java.util.ArrayList<>();
        this.spetroEvents = spetroEvents != null ? spetroEvents : new java.util.ArrayList<>();
        this.isDeckout = deckout;
        startAnim();
        repaint();
    }

    private void startAnim() {
        animProgress = 0f;
        knockoutAnimDone = false;
        if (animTimer != null) animTimer.stop();
        animTimer = new javax.swing.Timer(30, e -> {
            animProgress = Math.min(1f, animProgress + 0.025f);
            if (animProgress >= 1f) {
                knockoutAnimDone = true;
                ((javax.swing.Timer)e.getSource()).stop();
            }
            repaint();
        });
        animTimer.start();
    }

    @Override
    protected void initComponents() {
        playAgainBtn = createGoldButton("🎮  เล่นอีกครั้ง", 220, 50);
        menuBtn = createGoldButton("🏠  กลับหน้าหลัก", 220, 50);
    }

    @Override
    protected void setupLayout() {
        setLayout(new BorderLayout());
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 16));
        btnRow.setOpaque(false);
        btnRow.add(playAgainBtn); btnRow.add(menuBtn);
        add(btnRow, BorderLayout.SOUTH);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Background
        GradientPaint bg = new GradientPaint(0,0, new Color(8,35,15), getWidth(),getHeight(), new Color(15,10,40));
        g2d.setPaint(bg); g2d.fillRect(0,0,getWidth(),getHeight());

        // Stars
        drawStars(g2d);

        if (rankedPlayers == null || rankedPlayers.isEmpty()) { g2d.dispose(); super.paintComponent(g); return; }

        // Title
        g2d.setFont(new Font("Dialog", Font.BOLD, 36));
        String title = isDeckout ? "💀  DECKOUT! ไพ่กองหมด" : "🏆  ผลการแข่งขัน";
        FontMetrics fm = g2d.getFontMetrics();
        g2d.setColor(new Color(0,0,0,80));
        g2d.drawString(title, (getWidth()-fm.stringWidth(title))/2+2, 56);
        GradientPaint gp = new GradientPaint(0,20,new Color(255,240,100), 0,55,new Color(200,140,20));
        g2d.setPaint(gp);
        g2d.drawString(title, (getWidth()-fm.stringWidth(title))/2, 54);

        // Cards layout
        int n = rankedPlayers.size();
        int cardW = Math.min(200, (getWidth()-60)/n);
        int cardH = 320;
        int startX = (getWidth() - n*cardW - (n-1)*16) / 2;
        int startY = 80;

        for (int i = 0; i < n; i++) {
            Player p = rankedPlayers.get(i);
            int rank = i+1;
            int cx = startX + i*(cardW+16);
            drawPlayerCard(g2d, p, rank, cx, startY, cardW, cardH);
        }

        // Spetro events
        if (!spetroEvents.isEmpty()) {
            g2d.setFont(new Font("Dialog", Font.BOLD, 13));
            g2d.setColor(new Color(255,200,80));
            int sy = startY + cardH + 14;
            g2d.drawString("⚡ สเปโตรในเกมนี้:", startX, sy);
            for (int i = 0; i < spetroEvents.size(); i++) {
                g2d.setFont(new Font("Dialog", Font.PLAIN, 12));
                g2d.setColor(new Color(255,240,160));
                g2d.drawString("  • " + spetroEvents.get(i), startX, sy+18+i*18);
            }
        }

        // KNOCKOUT animation overlay (ไม่แสดงถ้า DECKOUT)
        if (knockoutPlayer != null && !isDeckout) {
            drawKnockoutAnim(g2d, startX, startY, cardW, cardH);
        }
        // DECKOUT overlay
        if (isDeckout && animProgress > 0.5f) {
            float da = Math.min(1f, (animProgress-0.5f)/0.3f);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, da*0.85f));
            g2d.setFont(new Font("Dialog", Font.BOLD, 48));
            String dt = "💀 DECKOUT";
            FontMetrics dtm = g2d.getFontMetrics();
            int dx = (getWidth()-dtm.stringWidth(dt))/2;
            int dy = startY + cardH + 50;
            // glow
            for (int gw=8;gw>0;gw--) {
                g2d.setColor(new Color(200,120,20, gw*15));
                g2d.setFont(new Font("Dialog",Font.BOLD,48+gw));
                g2d.drawString(dt, dx, dy);
            }
            g2d.setFont(new Font("Dialog",Font.BOLD,48));
            g2d.setColor(new Color(255,180,50));
            g2d.drawString(dt, dx, dy);
            g2d.setFont(new Font("Dialog",Font.PLAIN,16));
            g2d.setColor(new Color(220,200,140));
            String sub = "ไพ่กองหลักหมด — ไม่มี KNOCKOUT";
            dtm = g2d.getFontMetrics();
            g2d.drawString(sub, (getWidth()-dtm.stringWidth(sub))/2, dy+28);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,1f));
        }

        g2d.dispose();
        super.paintComponent(g);
    }

    private void drawPlayerCard(Graphics2D g2d, Player p, int rank, int cx, int cy, int cw, int ch) {
        boolean isFirst = rank == 1;
        boolean isKO = p.getName().equals(knockoutPlayer);
        boolean isVictim = knockoutVictims.contains(p.getName());

        // Card background
        Color cardBg = isFirst ? new Color(60,40,10) : new Color(15,50,25);
        Color borderColor = isFirst ? new Color(255,215,50) :
                           isKO ? new Color(100,200,255) : new Color(60,120,60);
        float borderW = isFirst ? 3f : isKO ? 2.5f : 1.5f;

        // slide-in animation
        float slideY = animProgress < 0.6f ? (1f-animProgress/0.6f)*ch : 0f;
        // stagger per rank
        float delay = rank * 0.12f;
        float localAnim = Math.max(0f, Math.min(1f, (animProgress - delay) / 0.6f));
        int ay = cy + (int)((1f-localAnim)*ch);

        g2d.setColor(cardBg);
        g2d.fillRoundRect(cx, ay, cw, ch, 16, 16);
        g2d.setColor(borderColor);
        g2d.setStroke(new BasicStroke(borderW));
        g2d.drawRoundRect(cx, ay, cw, ch, 16, 16);

        // Rank badge
        String rankStr = rank == 1 ? "🥇" : rank == 2 ? "🥈" : rank == 3 ? "🥉" : "#" + rank;
        g2d.setFont(new Font("Dialog", Font.BOLD, rank <= 3 ? 28 : 22));
        FontMetrics fm = g2d.getFontMetrics();
        g2d.setColor(rank == 1 ? new Color(255,220,50) : new Color(200,200,200));
        g2d.drawString(rankStr, cx+(cw-fm.stringWidth(rankStr))/2, ay+36);

        // มงกุฏ ถ้า rank 1 และเป็น KO player
        if (isFirst && isKO) {
            g2d.setFont(new Font("Dialog", Font.BOLD, 28));
            g2d.setColor(new Color(255,220,50));
            g2d.drawString("👑", cx+(cw-28)/2, ay+14);
        }

        // ชื่อ
        g2d.setFont(new Font("Dialog", Font.BOLD, 15));
        fm = g2d.getFontMetrics();
        String name = p.getName();
        if (name.length() > 10) name = name.substring(0,9)+"…";
        g2d.setColor(isFirst ? new Color(255,240,120) : TEXT_WHITE);
        g2d.drawString(name, cx+(cw-fm.stringWidth(name))/2, ay+60);

        // คะแนน
        g2d.setFont(new Font("Dialog", Font.BOLD, 26));
        fm = g2d.getFontMetrics();
        String score = String.valueOf(p.getTotalScore());
        g2d.setColor(isFirst ? new Color(255,215,50) : new Color(100,255,150));
        g2d.drawString(score, cx+(cw-fm.stringWidth(score))/2, ay+96);
        g2d.setFont(new Font("Dialog", Font.PLAIN, 11));
        g2d.setColor(new Color(160,200,160));
        String pt = "แต้มสะสม";
        fm = g2d.getFontMetrics();
        g2d.drawString(pt, cx+(cw-fm.stringWidth(pt))/2, ay+112);

        // ชนะรอบ
        g2d.setFont(new Font("Dialog", Font.PLAIN, 12));
        fm = g2d.getFontMetrics();
        String wins = "ชนะ " + p.getGamesWon() + " รอบ";
        g2d.setColor(new Color(180,220,180));
        g2d.drawString(wins, cx+(cw-fm.stringWidth(wins))/2, ay+134);

        // KO badge
        if (isKO) {
            g2d.setFont(new Font("Dialog", Font.BOLD, 12));
            g2d.setColor(new Color(100,220,255));
            String ko = "🥊 KNOCKOUT";
            fm = g2d.getFontMetrics();
            g2d.drawString(ko, cx+(cw-fm.stringWidth(ko))/2, ay+160);
        }
        if (isVictim && !isKO) {
            g2d.setFont(new Font("Dialog", Font.ITALIC, 11));
            String victimLabel = isDeckout ? "💀 DECKOUT" : "โดน KNOCKOUT";
            g2d.setColor(isDeckout ? new Color(200,160,80) : new Color(255,120,120));
            fm = g2d.getFontMetrics();
            g2d.drawString(victimLabel, cx+(cw-fm.stringWidth(victimLabel))/2, ay+160);
        }

        // divider
        g2d.setColor(new Color(60,120,60,80));
        g2d.setStroke(new BasicStroke(1f));
        g2d.drawLine(cx+12, ay+172, cx+cw-12, ay+172);

        // Score breakdown
        g2d.setFont(new Font("Dialog", Font.PLAIN, 10));
        g2d.setColor(new Color(140,180,140));
        String[] lines = {
            "Meld: +แต้ม",
            isKO ? "KO: +50" : "KO penalty: -50",
        };
        // แค่ hint สั้นๆ
        g2d.drawString(isKO ? "KNOCKOUT +50 แต้ม" : (isVictim ? "KO victim -50 แต้ม" : ""),
            cx+8, ay+188);
    }

    private void drawKnockoutAnim(Graphics2D g2d, int startX, int startY, int cardW, int cardH) {
        if (knockoutPlayer == null || knockoutVictims.isEmpty()) return;
        // หา index ของ KO player
        int koIdx = -1;
        for (int i = 0; i < rankedPlayers.size(); i++) {
            if (rankedPlayers.get(i).getName().equals(knockoutPlayer)) { koIdx = i; break; }
        }
        if (koIdx < 0) return;

        float t = Math.min(1f, animProgress * 1.5f);
        // easing
        t = t < 0.5f ? 2*t*t : -1+(4-2*t)*t;

        int koCenterX = startX + koIdx*(cardW+16) + cardW/2;
        int koCenterY = startY + 80;

        for (String victim : knockoutVictims) {
            int vIdx = -1;
            for (int i = 0; i < rankedPlayers.size(); i++) {
                if (rankedPlayers.get(i).getName().equals(victim)) { vIdx = i; break; }
            }
            if (vIdx < 0) continue;
            int vCenterX = startX + vIdx*(cardW+16) + cardW/2;
            int vCenterY = startY + 60;

            // glove animation: flies from KO toward victim
            int gx = (int)(koCenterX + (vCenterX-koCenterX)*t);
            int gy = (int)(koCenterY + (vCenterY-koCenterY)*t - 40*Math.sin(Math.PI*t));

            float alpha = t < 0.8f ? 1f : (1f-t)/0.2f;
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            // Draw glove emoji-style boxing glove
            g2d.setFont(new Font("Dialog", Font.BOLD, 32));
            // rotate toward victim
            double angle = Math.atan2(vCenterY-koCenterY, vCenterX-koCenterX);
            AffineTransform old = g2d.getTransform();
            g2d.rotate(angle, gx, gy);
            g2d.setColor(new Color(255,100,100));
            g2d.drawString("🥊", gx-16, gy+8);
            g2d.setTransform(old);

            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));

            // impact flash
            if (t > 0.85f) {
                float flash = (t-0.85f)/0.15f;
                g2d.setColor(new Color(255,80,80,(int)(flash*180)));
                g2d.fillOval(vCenterX-30, vCenterY-30, 60, 60);
                g2d.setFont(new Font("Dialog",Font.BOLD,20));
                g2d.setColor(new Color(255,255,100,(int)(flash*230)));
                g2d.drawString("KNOCKOUT!", vCenterX-50, vCenterY-40);
            }
        }
    }

    private void drawStars(Graphics2D g2d) {
        g2d.setColor(new Color(255,255,255,40));
        java.util.Random rnd = new java.util.Random(42);
        for (int i = 0; i < 60; i++) {
            int x = rnd.nextInt(Math.max(1,getWidth()));
            int y = rnd.nextInt(Math.max(1,getHeight()));
            int r = rnd.nextInt(2)+1;
            g2d.fillOval(x,y,r,r);
        }
    }

    public void addPlayAgainListener(ActionListener l) { playAgainBtn.addActionListener(l); }
    public void addMenuListener(ActionListener l) { menuBtn.addActionListener(l); }
}
