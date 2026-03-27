package com.dummygame.view;

import com.dummygame.controller.GameController;
import com.dummygame.model.*;
import java.util.*;
import com.dummygame.model.GameSettings;

import javax.swing.*;
import java.awt.*;

/**
 * Class: MainFrame (หน้าต่างหลัก)
 * หลักการ OOP: Encapsulation, Association
 * JFrame หลักที่ควบคุมการแสดงผลทั้งหมด
 */
public class MainFrame extends JFrame {

    // Encapsulation
    private CardLayout cardLayout;
    private JPanel mainContainer;

    private MainMenuPanel mainMenuPanel;
    private SettingsPanel settingsPanel;
    private GamePanel gamePanel;

    private GuidePanel guidePanel;
    private ResultPanel resultPanel;
    private GameController controller;

    private static final String MENU_SCREEN    = "MENU";
    private static final String SETTINGS_SCREEN = "SETTINGS";
    private static final String GAME_SCREEN     = "GAME";
    private static final String GUIDE_SCREEN    = "GUIDE";
    private static final String RESULT_SCREEN   = "RESULT";

    public MainFrame() {
        controller = new GameController();
        setupFrame();
        initPanels();
        setupNavigation();
        showScreen(MENU_SCREEN);
    }

    private void setupFrame() {
        setTitle("🃏 ไพ่ดัมมี่ - Dummy Card Game");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1000, 720);
        setMinimumSize(new Dimension(900, 650));
        setLocationRelativeTo(null);
        setResizable(true);

        // Custom close button
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                confirmExit();
            }
        });

        // Set taskbar icon
        try {
            ImageIcon icon = createCardIcon();
            setIconImage(icon.getImage());
        } catch (Exception ignored) {}
    }

    private ImageIcon createCardIcon() {
        // สร้าง icon ง่ายๆ ด้วย Graphics
        Image img = new java.awt.image.BufferedImage(32, 32, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = (Graphics2D) img.getGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRoundRect(2, 2, 28, 28, 5, 5);
        g.setColor(Color.RED);
        g.setFont(new Font("Serif", Font.BOLD, 20));
        g.drawString("♦", 6, 24);
        g.dispose();
        return new ImageIcon(img);
    }

    private void initPanels() {
        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);
        mainContainer.setBackground(Color.BLACK);

        mainMenuPanel = new MainMenuPanel();
        settingsPanel = new SettingsPanel();

        guidePanel = new GuidePanel();
        guidePanel.addBackListener(e -> showScreen(MENU_SCREEN));

        mainContainer.add(mainMenuPanel, MENU_SCREEN);
        mainContainer.add(settingsPanel, SETTINGS_SCREEN);
        mainContainer.add(guidePanel, GUIDE_SCREEN);
        resultPanel = new ResultPanel();
        setupResultPanel();
        mainContainer.add(resultPanel, RESULT_SCREEN);
        // GamePanel จะถูกสร้างเมื่อกด Play

        add(mainContainer);
    }

    private void setupNavigation() {
        // MainMenu -> Play
        mainMenuPanel.addPlayListener(e -> {
            startNewGame();
        });

        // MainMenu -> Settings
        mainMenuPanel.addSettingsListener(e -> {
            settingsPanel.loadCurrentSettings();
            showScreen(SETTINGS_SCREEN);
        });

        // MainMenu -> Guide
        mainMenuPanel.addGuideListener(e -> showScreen(GUIDE_SCREEN));

        // MainMenu -> Quit
        mainMenuPanel.addQuitListener(e -> confirmExit());

        // Settings -> Save
        settingsPanel.addSaveListener(e -> {
            settingsPanel.saveSettings();
            JOptionPane.showMessageDialog(this,
                "✅ บันทึกการตั้งค่าเรียบร้อยแล้ว", "บันทึก", JOptionPane.INFORMATION_MESSAGE);
            showScreen(MENU_SCREEN);
        });

        // Settings -> Back
        settingsPanel.addBackListener(e -> showScreen(MENU_SCREEN));

        // Settings -> Reset
        settingsPanel.addResetListener(e -> {
            int res = JOptionPane.showConfirmDialog(this,
                "รีเซ็ตการตั้งค่าทั้งหมดเป็นค่าเริ่มต้น?", "ยืนยัน",
                JOptionPane.YES_NO_OPTION);
            if (res == JOptionPane.YES_OPTION) {
                GameSettings.getInstance().resetToDefault();
                settingsPanel.loadCurrentSettings();
            }
        });
    }

    private void setupResultPanel() {
        resultPanel.addPlayAgainListener(e -> startNewGame());
        resultPanel.addMenuListener(e -> showScreen(MENU_SCREEN));
    }

    private void startNewGame() {
        // สร้าง GamePanel ใหม่ทุกครั้ง
        if (gamePanel != null) {
            mainContainer.remove(gamePanel);
        }
        gamePanel = new GamePanel(controller);
        gamePanel.addMenuListener(e -> {
            int res = JOptionPane.showConfirmDialog(this,
                "กลับหน้าหลัก? เกมปัจจุบันจะถูกยกเลิก", "ออกจากเกม",
                JOptionPane.YES_NO_OPTION);
            if (res == JOptionPane.YES_OPTION) showScreen(MENU_SCREEN);
        });
        // Show ResultPanel when game ends
        controller.addObserver(new com.dummygame.model.GameObserver() {
            @Override public void onGameStateChanged(String event, Object data) {}
            @Override public void onTurnChanged(com.dummygame.model.Player p) {}
            @Override public void onGameOver(com.dummygame.model.Player winner) {
                javax.swing.SwingUtilities.invokeLater(() -> {
                    try { Thread.sleep(600); } catch (Exception ignored) {}
                    javax.swing.SwingUtilities.invokeLater(() -> showGameResult());
                });
            }
        });
        mainContainer.add(gamePanel, GAME_SCREEN);

        controller.startNewGame();
        showScreen(GAME_SCREEN);
        gamePanel.refreshUI();
    }

    private void showScreen(String screenName) {
        cardLayout.show(mainContainer, screenName);
        revalidate();
        repaint();
    }

    private void showGameResult() {
        com.dummygame.model.GameState gs = controller.getGameState();
        if (gs == null) return;
        java.util.List<com.dummygame.model.Player> sorted = new java.util.ArrayList<>(gs.getPlayers());
        sorted.sort((a,b) -> b.getTotalScore() - a.getTotalScore());
        resultPanel.setResults(sorted, gs.getKnockoutPlayer(),
            gs.getKnockoutVictims(), gs.getSpetroEvents(), gs.isDeckout());
        showScreen(RESULT_SCREEN);
    }

    private void confirmExit() {
        int res = JOptionPane.showConfirmDialog(
            this,
            "ต้องการออกจากเกมหรือไม่?",
            "ออกจากเกม",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        if (res == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}
