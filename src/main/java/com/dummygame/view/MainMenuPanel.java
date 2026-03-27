package com.dummygame.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.geom.*;

/**
 * Class: MainMenuPanel (หน้าเมนูหลัก)
 * หลักการ OOP: Inheritance (extends BasePanel), Overriding
 */
public class MainMenuPanel extends BasePanel {

    private JButton playButton;
    private JButton settingsButton;
    private JButton guideButton;
    private JButton quitButton;
    private JLabel titleLabel;
    private JLabel subtitleLabel;

    // Floating animation
    private float animOffset = 0;
    private Timer animTimer;

    public MainMenuPanel() {
        super();
        startAnimation();
    }

    /**
     * Overriding: Override initComponents() จาก BasePanel
     */
    @Override
    protected void initComponents() {
        titleLabel = new JLabel("ไพ่ดัมมี่", JLabel.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Font f = new Font("Dialog", Font.BOLD, 52);
                g2d.setFont(f);
                FontMetrics fm = g2d.getFontMetrics();
                int tx = (getWidth() - fm.stringWidth(getText())) / 2;
                int ty = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                // เงา
                g2d.setColor(new Color(0, 0, 0, 120));
                g2d.drawString(getText(), tx + 3, ty + 3);
                // Gradient สีทอง
                GradientPaint gp = new GradientPaint(0, ty - fm.getAscent(), new Color(255, 240, 120),
                        0, ty, new Color(200, 150, 30));
                g2d.setPaint(gp);
                g2d.drawString(getText(), tx, ty);
                g2d.dispose();
            }
        };
        titleLabel.setFont(new Font("Dialog", Font.BOLD, 52));
        titleLabel.setPreferredSize(new Dimension(500, 80));

        subtitleLabel = new JLabel("Dummy Card Game", JLabel.CENTER);
        subtitleLabel.setFont(new Font("Dialog", Font.ITALIC, 20));
        subtitleLabel.setForeground(new Color(180, 220, 180));

        playButton = createGoldButton("🃏  เริ่มเล่นเกม  (Play Game)", 280, 55);
        settingsButton = createGoldButton("⚙  การตั้งค่า  (Settings)", 280, 55);
        guideButton = createGoldButton("📖  คู่มือการเล่น  (Guide)", 280, 55);
        quitButton = createRedButton("✕  ออกจากเกม  (Quit)", 280, 55);
    }

    /**
     * Overriding: Override setupLayout()
     */
    @Override
    protected void setupLayout() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 20, 5, 20);
        add(titleLabel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 20, 30, 20);
        add(subtitleLabel, gbc);

        // Card suit decorations
        JLabel suitLabel = new JLabel("♠  ♥  ♦  ♣", JLabel.CENTER);
        suitLabel.setFont(new Font("Dialog", Font.BOLD, 36));
        suitLabel.setForeground(new Color(180, 180, 180, 120));
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 20, 25, 20);
        add(suitLabel, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(8, 20, 8, 20);
        add(playButton, gbc);

        gbc.gridy = 4;
        add(settingsButton, gbc);

        gbc.gridy = 5;
        add(guideButton, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(8, 20, 30, 20);
        add(quitButton, gbc);

        // Version label
        JLabel versionLabel = new JLabel("v1.0 - โปรเจคจบการศึกษา", JLabel.CENTER);
        versionLabel.setFont(new Font("Dialog", Font.PLAIN, 11));
        versionLabel.setForeground(new Color(150, 180, 150, 150));
        gbc.gridy = 7;
        gbc.insets = new Insets(10, 20, 5, 20);
        add(versionLabel, gbc);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Background gradient
        GradientPaint bg = new GradientPaint(0, 0, new Color(10, 45, 20),
                getWidth(), getHeight(), new Color(5, 25, 50));
        g2d.setPaint(bg);
        g2d.fillRect(0, 0, getWidth(), getHeight());

        // เส้นลาย diagonal
        g2d.setColor(new Color(255, 255, 255, 8));
        for (int i = -getHeight(); i < getWidth() + getHeight(); i += 30) {
            g2d.drawLine(i, 0, i + getHeight(), getHeight());
        }

        // วงกลม glow ตรงกลาง
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        RadialGradientPaint glow = new RadialGradientPaint(
                cx, cy + animOffset * 20,
                Math.min(getWidth(), getHeight()) * 0.5f,
                new float[]{0f, 1f},
                new Color[]{new Color(50, 120, 60, 40), new Color(0, 0, 0, 0)}
        );
        g2d.setPaint(glow);
        g2d.fillOval(0, 0, getWidth(), getHeight());

        // ไพ่ตกแต่ง background (มุมๆ)
        drawDecorativeCards(g2d);

        g2d.dispose();
        super.paintComponent(g);
    }

    private void drawDecorativeCards(Graphics2D g2d) {
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.08f));
        String[] suits = {"♠", "♥", "♦", "♣"};
        int[][] positions = {{50, 80}, {getWidth()-120, 60}, {30, getHeight()-150}, {getWidth()-100, getHeight()-120}};
        int[] rotations = {-15, 20, 10, -25};

        for (int i = 0; i < suits.length; i++) {
            Graphics2D gc = (Graphics2D) g2d.create();
            gc.rotate(Math.toRadians(rotations[i] + animOffset * 3), positions[i][0] + 35, positions[i][1] + 50);
            gc.setColor(Color.WHITE);
            gc.fillRoundRect(positions[i][0], positions[i][1], 70, 100, 10, 10);
            gc.setFont(new Font("Dialog", Font.BOLD, 36));
            gc.setColor(i % 2 == 0 ? new Color(100, 100, 100) : new Color(180, 50, 50));
            gc.drawString(suits[i], positions[i][0] + 15, positions[i][1] + 65);
            gc.dispose();
        }
    }

    private void startAnimation() {
        animTimer = new Timer(50, e -> {
            animOffset = (float) Math.sin(System.currentTimeMillis() / 2000.0);
            repaint();
        });
        animTimer.start();
    }

    // ===== Button Listeners =====

    public void addPlayListener(ActionListener l) { playButton.addActionListener(l); }
    public void addSettingsListener(ActionListener l) { settingsButton.addActionListener(l); }
    public void addGuideListener(ActionListener l) { guideButton.addActionListener(l); }
    public void addQuitListener(ActionListener l) { quitButton.addActionListener(l); }
}
