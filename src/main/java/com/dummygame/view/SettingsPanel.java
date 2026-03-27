package com.dummygame.view;

import com.dummygame.model.ComputerPlayer;
import com.dummygame.model.GameSettings;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * Class: SettingsPanel (หน้าตั้งค่า)
 * หลักการ OOP: Inheritance (extends BasePanel), Overriding
 */
public class SettingsPanel extends BasePanel {

    private JTextField playerNameField;
    private JComboBox<String> numPlayersCombo;
    private JComboBox<String> difficultyCombo;
    private JComboBox<String> cardsPerPlayerCombo;
    private JCheckBox animationCheckBox;
    private JButton saveButton;
    private JButton backButton;
    private JButton resetButton;

    private GameSettings settings;

    public SettingsPanel() {
        super();
        this.settings = GameSettings.getInstance();
        loadCurrentSettings();
    }

    @Override
    protected void initComponents() {
        settings = GameSettings.getInstance();

        playerNameField = new JTextField(15);
        playerNameField.setFont(BODY_FONT);
        playerNameField.setBackground(Color.WHITE);
        playerNameField.setForeground(new Color(20, 20, 20));
        playerNameField.setCaretColor(new Color(20, 20, 20));
        playerNameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(GOLD_COLOR, 1),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));

        numPlayersCombo = createStyledCombo(new String[]{"2 คน", "3 คน", "4 คน"});
        difficultyCombo = createStyledCombo(new String[]{"ง่าย", "ปานกลาง", "ยาก"});
        cardsPerPlayerCombo = createStyledCombo(new String[]{"7 ใบ", "10 ใบ", "13 ใบ"});

        animationCheckBox = createStyledCheckBox("เปิด Animation");

        saveButton = createGoldButton("💾  บันทึกการตั้งค่า", 240, 48);
        backButton = createGoldButton("◀  กลับหน้าหลัก", 240, 48);
        resetButton = createRedButton("↺  รีเซ็ตค่าเริ่มต้น", 240, 48);
    }

    @Override
    protected void setupLayout() {
        setLayout(new BorderLayout());

        // Title
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titlePanel.setOpaque(false);
        JLabel title = new JLabel("⚙  การตั้งค่าเกม", JLabel.CENTER);
        title.setFont(new Font("Dialog", Font.BOLD, 32));
        title.setForeground(new Color(60, 40, 10));
        title.setFont(new Font("Dialog", Font.BOLD, 36));
        titlePanel.add(title);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 10, 0));
        add(titlePanel, BorderLayout.NORTH);

        // Main content
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 15, 8, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- Player Section ---
        addSectionTitle(contentPanel, gbc, "👤  ผู้เล่น", 0);
        addSettingRow(contentPanel, gbc, "ชื่อผู้เล่น:", playerNameField, 1);
        addSettingRow(contentPanel, gbc, "จำนวนผู้เล่น:", numPlayersCombo, 2);

        // --- Game Section ---
        addSectionTitle(contentPanel, gbc, "🃏  การเล่น", 3);
        addSettingRow(contentPanel, gbc, "ไพ่ต่อคน:", cardsPerPlayerCombo, 4);
        addSettingRow(contentPanel, gbc, "ระดับ AI:", difficultyCombo, 5);

        // --- Visual Section ---
        addSectionTitle(contentPanel, gbc, "🎨  การแสดงผล", 6);
        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        contentPanel.add(animationCheckBox, gbc);
        gbc.gridwidth = 1;

        JScrollPane scroll = new JScrollPane(contentPanel);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        btnPanel.setOpaque(false);
        btnPanel.add(backButton);
        btnPanel.add(saveButton);
        btnPanel.add(resetButton);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void addSectionTitle(JPanel panel, GridBagConstraints gbc, String title, int row) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 15, 4, 15);
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Dialog", Font.BOLD, 15));
        lbl.setForeground(new Color(140, 90, 10));
        lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(GOLD_COLOR.getRed(), GOLD_COLOR.getGreen(), GOLD_COLOR.getBlue(), 80)));
        panel.add(lbl, gbc);
        gbc.gridwidth = 1;
        gbc.insets = new Insets(8, 15, 8, 15);
    }

    private void addSettingRow(JPanel panel, GridBagConstraints gbc, String labelText, JComponent comp, int row) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3;
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(BODY_FONT);
        lbl.setForeground(new Color(30, 30, 30));
        panel.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        panel.add(comp, gbc);
    }

    private void addCheckBoxRow(JPanel panel, GridBagConstraints gbc, JCheckBox cb1, JCheckBox cb2, int row) {
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(cb1, gbc);
        gbc.gridx = 1;
        panel.add(cb2, gbc);
    }

    private JComboBox<String> createStyledCombo(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setFont(BODY_FONT);
        combo.setBackground(Color.WHITE);
        combo.setForeground(new Color(20, 20, 20));
        combo.setBorder(BorderFactory.createLineBorder(GOLD_COLOR, 1));
        return combo;
    }

    private JCheckBox createStyledCheckBox(String text) {
        JCheckBox cb = new JCheckBox(text);
        cb.setFont(BODY_FONT);
        cb.setForeground(new Color(30, 30, 30));
        cb.setOpaque(false);
        cb.setBackground(new Color(240,240,240));
        return cb;
    }

    public void loadCurrentSettings() {
        if (settings == null) return;
        playerNameField.setText(settings.getPlayerName());
        numPlayersCombo.setSelectedIndex(settings.getNumberOfPlayers() - 2);
        animationCheckBox.setSelected(settings.isAnimationEnabled());

        switch (settings.getAiDifficulty()) {
            case EASY:   difficultyCombo.setSelectedIndex(0); break;
            case MEDIUM: difficultyCombo.setSelectedIndex(1); break;
            case HARD:   difficultyCombo.setSelectedIndex(2); break;
        }
        switch (settings.getCardsPerPlayer()) {
            case 7:  cardsPerPlayerCombo.setSelectedIndex(0); break;
            case 10: cardsPerPlayerCombo.setSelectedIndex(1); break;
            default: cardsPerPlayerCombo.setSelectedIndex(2); break;
        }

    }

    public void saveSettings() {
        settings.setPlayerName(playerNameField.getText());
        settings.setNumberOfPlayers(numPlayersCombo.getSelectedIndex() + 2);
        settings.setAnimationEnabled(animationCheckBox.isSelected());

        ComputerPlayer.Difficulty[] diffs = {
            ComputerPlayer.Difficulty.EASY,
            ComputerPlayer.Difficulty.MEDIUM,
            ComputerPlayer.Difficulty.HARD
        };
        settings.setAiDifficulty(diffs[difficultyCombo.getSelectedIndex()]);

        int[] cards = {7, 10, 13};
        settings.setCardsPerPlayer(cards[cardsPerPlayerCombo.getSelectedIndex()]);


    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        GradientPaint bg = new GradientPaint(0, 0, new Color(245, 245, 245),
                getWidth(), getHeight(), new Color(225, 225, 230));
        g2d.setPaint(bg);
        g2d.fillRect(0, 0, getWidth(), getHeight());
        g2d.dispose();
        super.paintComponent(g);
    }

    public void addSaveListener(ActionListener l) { saveButton.addActionListener(l); }
    public void addBackListener(ActionListener l) { backButton.addActionListener(l); }
    public void addResetListener(ActionListener l) { resetButton.addActionListener(l); }
}
