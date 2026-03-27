package com.dummygame;

import com.dummygame.view.MainFrame;
import javax.swing.*;
import java.awt.*;

/**
 * Class: Main (จุดเริ่มต้นโปรแกรม)
 * Entry point ของโปรแกรมไพ่ดัมมี่
 *
 * ===================================================
 * หลักการ OOP ที่ใช้ในโปรเจคนี้:
 * ===================================================
 * 1. Encapsulation   - Card, Player, GameSettings, GameState
 *                      (private fields + getters/setters)
 *
 * 2. Association     - Player มี Card (hand)
 *                      GameState มี Deck, DiscardPile, Players
 *                      GameController มี GameState, GameSettings
 *
 * 3. Inheritance     - HumanPlayer extends Player
 *                      ComputerPlayer extends Player
 *                      MainMenuPanel extends BasePanel
 *                      SettingsPanel extends BasePanel
 *                      GamePanel extends BasePanel
 *
 * 4. Polymorphism    - Player reference ชี้ไปที่ HumanPlayer/ComputerPlayer
 *                      BasePanel reference ใช้กับทุก panel
 *
 * 5. Overloading     - drawCard(Deck), drawCard(DiscardPile) ใน Player
 *                      dealCards(int) ใน Deck
 *                      drawCard(g2d,card,x,y), drawCard(g2d,card,x,y,selected)
 *                      ใน CardRenderer
 *                      createGoldButton(text), createGoldButton(text,w,h)
 *                      ใน BasePanel
 *
 * 6. Overriding      - HumanPlayer.getPlayerType(), ComputerPlayer.getPlayerType()
 *                      HumanPlayer.chooseCardToDiscard(), ComputerPlayer.chooseCardToDiscard()
 *                      paintComponent() ใน MainMenuPanel, SettingsPanel, GamePanel
 *
 * 7. Abstract Class  - Player (abstract class)
 *                      BasePanel (abstract class)
 *                      มี abstract methods: getPlayerType(), chooseCardToDiscard()
 *                      initComponents(), setupLayout()
 *
 * 8. Interface Class - Playable interface (drawCard, discardCard, isWinner, calculateScore)
 *                      GameObserver interface (onGameStateChanged, onTurnChanged, onGameOver)
 * ===================================================
 *
 * Classes ทั้งหมด (12 classes + 2 interfaces + 2 enums):
 * Model:       Card, Deck, DiscardPile, CardGroup, Player(abstract),
 *              HumanPlayer, ComputerPlayer, GameSettings, GameState
 * Controller:  GameController
 * View:        BasePanel(abstract), MainMenuPanel, SettingsPanel, GamePanel, MainFrame
 * Util:        CardRenderer
 * Interface:   Playable, GameObserver
 */
public class Main {

    public static void main(String[] args) {
        // ตั้งค่า Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // ใช้ default L&F
        }

        // ปรับ font สำหรับภาษาไทย
        Font thaiFont = new Font("TH Sarabun New", Font.PLAIN, 14);
        if (!thaiFont.getFamily().equals("TH Sarabun New")) {
            thaiFont = new Font("Dialog", Font.PLAIN, 14);
        }

        // Custom UI defaults
        UIManager.put("OptionPane.messageFont", new Font("Dialog", Font.PLAIN, 14));
        UIManager.put("OptionPane.buttonFont", new Font("Dialog", Font.BOLD, 13));
        UIManager.put("ComboBox.font", new Font("Dialog", Font.PLAIN, 13));
        UIManager.put("Label.font", new Font("Dialog", Font.PLAIN, 13));
        UIManager.put("Button.font", new Font("Dialog", Font.BOLD, 13));
        UIManager.put("TextField.font", new Font("Dialog", Font.PLAIN, 13));

        // เปิด window บน Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);

            // Splash message
            System.out.println("===================================");
            System.out.println("  ไพ่ดัมมี่ - Dummy Card Game");
            System.out.println("  Version 1.0");
            System.out.println("  โปรเจคจบการศึกษา - Java OOP");
            System.out.println("===================================");
        });
    }
}
