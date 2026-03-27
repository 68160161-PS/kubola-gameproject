package com.dummygame.util;

import com.dummygame.model.Card;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Class: CardRenderer (วาดรูปไพ่)
 * หลักการ OOP: Encapsulation, Overloading
 * Utility class สำหรับวาดรูปไพ่บน GUI
 */
public class CardRenderer {

    // Constants สำหรับขนาดไพ่
    public static final int CARD_WIDTH = 70;
    public static final int CARD_HEIGHT = 100;
    public static final int CARD_ARC = 10;

    // Colors
    private static final Color CARD_FACE_COLOR = new Color(255, 252, 245);
    private static final Color CARD_BACK_COLOR = new Color(30, 90, 180);
    private static final Color CARD_BORDER_COLOR = new Color(180, 160, 120);
    private static final Color CARD_SELECTED_COLOR = new Color(255, 230, 50, 80);
    private static final Color CARD_HOVER_COLOR = new Color(200, 230, 255, 60);
    private static final Color CARD_SHADOW_COLOR = new Color(0, 0, 0, 60);

    private static final Font RANK_FONT_LARGE = new Font("Serif", Font.BOLD, 22);
    private static final Font RANK_FONT_SMALL = new Font("Serif", Font.BOLD, 12);
    private static final Font SUIT_FONT = new Font("Serif", Font.PLAIN, 28);

    /**
     * Overloading: วาดไพ่ที่ตำแหน่ง x,y
     */
    public static void drawCard(Graphics2D g2d, Card card, int x, int y) {
        drawCard(g2d, card, x, y, false, false);
    }

    /**
     * Overloading: วาดไพ่พร้อม selected state
     */
    public static void drawCard(Graphics2D g2d, Card card, int x, int y, boolean selected) {
        drawCard(g2d, card, x, y, selected, false);
    }

    /**
     * Overloading: วาดไพ่ครบ parameter
     */
    public static void drawCard(Graphics2D g2d, Card card, int x, int y, boolean selected, boolean hovered) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // เงา
        g2d.setColor(CARD_SHADOW_COLOR);
        g2d.fill(new RoundRectangle2D.Float(x + 3, y + 3, CARD_WIDTH, CARD_HEIGHT, CARD_ARC, CARD_ARC));

        RoundRectangle2D cardShape = new RoundRectangle2D.Float(x, y, CARD_WIDTH, CARD_HEIGHT, CARD_ARC, CARD_ARC);

        if (card == null || !card.isFaceUp()) {
            // วาดหลังไพ่
            drawCardBack(g2d, cardShape, x, y);
        } else {
            // วาดหน้าไพ่
            drawCardFace(g2d, card, cardShape, x, y);
        }

        // Highlight ถ้า selected
        if (selected) {
            g2d.setColor(CARD_SELECTED_COLOR);
            g2d.fill(cardShape);
            g2d.setColor(new Color(255, 200, 0));
            g2d.setStroke(new BasicStroke(2.5f));
            g2d.draw(cardShape);
        } else if (hovered) {
            g2d.setColor(CARD_HOVER_COLOR);
            g2d.fill(cardShape);
        }

        // เส้นขอบ
        g2d.setColor(CARD_BORDER_COLOR);
        g2d.setStroke(new BasicStroke(1.0f));
        g2d.draw(cardShape);
    }

    private static void drawCardFace(Graphics2D g2d, Card card, Shape shape, int x, int y) {
        // Background
        g2d.setColor(CARD_FACE_COLOR);
        g2d.fill(shape);

        Color textColor = card.isRed() ? new Color(200, 30, 30) : new Color(20, 20, 50);
        g2d.setColor(textColor);

        // Rank บนซ้าย
        g2d.setFont(RANK_FONT_SMALL);
        g2d.drawString(card.getRank().getSymbol(), x + 5, y + 15);
        g2d.setFont(new Font("Serif", Font.PLAIN, 11));
        g2d.drawString(card.getSuit().getSymbol(), x + 5, y + 26);

        // Rank ล่างขวา (กลับหัว)
        Graphics2D g2dRotated = (Graphics2D) g2d.create();
        g2dRotated.rotate(Math.PI, x + CARD_WIDTH - 5, y + CARD_HEIGHT - 5);
        g2dRotated.setFont(RANK_FONT_SMALL);
        g2dRotated.setColor(textColor);
        g2dRotated.drawString(card.getRank().getSymbol(), x + CARD_WIDTH - 5 - 10, y + CARD_HEIGHT - 5 - 12);
        g2dRotated.setFont(new Font("Serif", Font.PLAIN, 11));
        g2dRotated.drawString(card.getSuit().getSymbol(), x + CARD_WIDTH - 5 - 10, y + CARD_HEIGHT - 5 - 1);
        g2dRotated.dispose();

        // สัญลักษณ์ใหญ่กลางไพ่
        g2d.setFont(SUIT_FONT);
        g2d.setColor(textColor);
        FontMetrics fm = g2d.getFontMetrics();
        String suitStr = card.getSuit().getSymbol();
        int sw = fm.stringWidth(suitStr);
        g2d.drawString(suitStr, x + (CARD_WIDTH - sw) / 2, y + CARD_HEIGHT / 2 + 5);

        // Rank กลาง
        g2d.setFont(RANK_FONT_LARGE);
        fm = g2d.getFontMetrics();
        String rankStr = card.getRank().getSymbol();
        int rw = fm.stringWidth(rankStr);
        g2d.drawString(rankStr, x + (CARD_WIDTH - rw) / 2, y + CARD_HEIGHT / 2 - 12);
    }

    private static void drawCardBack(Graphics2D g2d, Shape shape, int x, int y) {
        // Gradient background
        GradientPaint gradient = new GradientPaint(
            x, y, new Color(25, 75, 160),
            x + CARD_WIDTH, y + CARD_HEIGHT, new Color(10, 40, 100)
        );
        g2d.setPaint(gradient);
        g2d.fill(shape);

        // ลายไพ่หลัง
        g2d.setColor(new Color(255, 255, 255, 30));
        for (int i = -CARD_HEIGHT; i < CARD_WIDTH + CARD_HEIGHT; i += 8) {
            g2d.drawLine(x + i, y, x + i - CARD_HEIGHT, y + CARD_HEIGHT);
        }

        // กรอบในไพ่หลัง
        g2d.setColor(new Color(255, 200, 50, 150));
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.draw(new RoundRectangle2D.Float(x + 5, y + 5, CARD_WIDTH - 10, CARD_HEIGHT - 10, 6, 6));

        // ตัวอักษร D กลาง
        g2d.setFont(new Font("Serif", Font.BOLD, 20));
        g2d.setColor(new Color(255, 220, 80, 200));
        g2d.drawString("D", x + CARD_WIDTH / 2 - 7, y + CARD_HEIGHT / 2 + 8);
    }

    /**
     * Overloading: วาดไพ่ขนาดเล็ก
     */
    public static void drawSmallCard(Graphics2D g2d, Card card, int x, int y) {
        int sw = 45, sh = 65;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        RoundRectangle2D shape = new RoundRectangle2D.Float(x, y, sw, sh, 8, 8);

        g2d.setColor(CARD_SHADOW_COLOR);
        g2d.fill(new RoundRectangle2D.Float(x + 2, y + 2, sw, sh, 8, 8));

        if (card == null || !card.isFaceUp()) {
            g2d.setColor(CARD_BACK_COLOR);
            g2d.fill(shape);
        } else {
            g2d.setColor(CARD_FACE_COLOR);
            g2d.fill(shape);
            Color tc = card.isRed() ? new Color(200, 30, 30) : new Color(20, 20, 50);
            g2d.setColor(tc);
            g2d.setFont(new Font("Serif", Font.BOLD, 14));
            g2d.drawString(card.getRank().getSymbol(), x + 3, y + 14);
            g2d.setFont(new Font("Serif", Font.PLAIN, 16));
            FontMetrics fm = g2d.getFontMetrics();
            String s = card.getSuit().getSymbol();
            g2d.drawString(s, x + (sw - fm.stringWidth(s)) / 2, y + sh / 2 + 6);
        }
        g2d.setColor(CARD_BORDER_COLOR);
        g2d.setStroke(new BasicStroke(1.0f));
        g2d.draw(shape);
    }
}
