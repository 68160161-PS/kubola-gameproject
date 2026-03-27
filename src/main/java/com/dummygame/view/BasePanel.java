package com.dummygame.view;

import javax.swing.*;
import java.awt.*;

/**
 * Abstract Class: BasePanel
 * หลักการ OOP: Abstract Class, Inheritance
 * Base class สำหรับทุก Panel ใน GUI
 */
public abstract class BasePanel extends JPanel {

    // สีและ font มาตรฐาน
    protected static final Color BG_DARK = new Color(18, 60, 30);
    protected static final Color BG_MEDIUM = new Color(25, 80, 42);
    protected static final Color BG_LIGHT = new Color(35, 110, 55);
    protected static final Color GOLD_COLOR = new Color(212, 175, 55);
    protected static final Color GOLD_DARK = new Color(160, 120, 30);
    protected static final Color TEXT_WHITE = new Color(255, 250, 235);
    protected static final Color TEXT_GOLD = new Color(255, 215, 80);
    protected static final Color ACCENT_RED = new Color(200, 50, 50);
    protected static final Color ACCENT_BLUE = new Color(50, 120, 220);

    protected static final Font TITLE_FONT = new Font("Dialog", Font.BOLD, 36);
    protected static final Font SUBTITLE_FONT = new Font("Dialog", Font.BOLD, 20);
    protected static final Font BODY_FONT = new Font("Dialog", Font.PLAIN, 14);
    protected static final Font BUTTON_FONT = new Font("Dialog", Font.BOLD, 15);
    protected static final Font SMALL_FONT = new Font("Dialog", Font.PLAIN, 12);

    public BasePanel() {
        super();
        setupPanel();
    }

    /**
     * Abstract method: แต่ละ panel ต้อง initialize ส่วนประกอบของตัวเอง
     * Polymorphism: แต่ละ subclass implement ต่างกัน
     */
    protected abstract void initComponents();

    /**
     * Abstract method: Setup layout ของ panel
     */
    protected abstract void setupLayout();

    private void setupPanel() {
        setOpaque(false);
        initComponents();
        setupLayout();
    }

    /**
     * สร้าง JButton สไตล์ทอง
     */
    protected JButton createGoldButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (getModel().isPressed()) {
                    g2d.setPaint(new GradientPaint(0, 0, GOLD_DARK, 0, getHeight(), GOLD_COLOR.darker()));
                } else if (getModel().isRollover()) {
                    g2d.setPaint(new GradientPaint(0, 0, new Color(240, 210, 100), 0, getHeight(), GOLD_COLOR));
                } else {
                    g2d.setPaint(new GradientPaint(0, 0, new Color(235, 200, 80), 0, getHeight(), GOLD_DARK));
                }
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                g2d.setColor(new Color(100, 70, 10));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);

                g2d.setFont(BUTTON_FONT);
                g2d.setColor(new Color(50, 30, 5));
                FontMetrics fm = g2d.getFontMetrics();
                int tw = fm.stringWidth(getText());
                g2d.drawString(getText(), (getWidth() - tw) / 2, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2d.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(220, 48));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /**
     * Overloading: สร้าง JButton ขนาดกำหนดเอง
     */
    protected JButton createGoldButton(String text, int width, int height) {
        JButton btn = createGoldButton(text);
        btn.setPreferredSize(new Dimension(width, height));
        return btn;
    }

    /**
     * สร้าง JButton สีแดง (Danger)
     */
    protected JButton createRedButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getModel().isRollover() ? new Color(220, 60, 60) : new Color(180, 40, 40);
                g2d.setPaint(new GradientPaint(0, 0, base.brighter(), 0, getHeight(), base));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2d.setColor(new Color(100, 20, 20));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 12, 12);
                g2d.setFont(BUTTON_FONT);
                g2d.setColor(TEXT_WHITE);
                FontMetrics fm = g2d.getFontMetrics();
                int tw = fm.stringWidth(getText());
                g2d.drawString(getText(), (getWidth() - tw) / 2, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2d.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(220, 48));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /**
     * Overloading: สร้าง JButton สีแดง ขนาดกำหนดเอง
     */
    protected JButton createRedButton(String text, int width, int height) {
        JButton btn = createRedButton(text);
        btn.setPreferredSize(new Dimension(width, height));
        return btn;
    }

    /**
     * สร้าง label สไตล์ทอง
     */
    protected JLabel createGoldLabel(String text, Font font) {
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setFont(font);
        label.setForeground(TEXT_GOLD);
        return label;
    }
}
