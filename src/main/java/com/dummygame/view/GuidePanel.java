package com.dummygame.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionListener;

public class GuidePanel extends BasePanel {

    private JButton backButton;
    private JTabbedPane tabs;

    @Override
    protected void initComponents() {
        backButton = createGoldButton("◀  กลับหน้าหลัก", 220, 48);
        tabs = new JTabbedPane();
        tabs.setFont(new Font("Dialog", Font.BOLD, 13));
        tabs.setBackground(new Color(15, 55, 25));
        tabs.setForeground(new Color(230, 200, 80));

        tabs.addTab("📋 ภาพรวม", createOverviewTab());
        tabs.addTab("🎮 วิธีเล่น", createHowToPlayTab());
        tabs.addTab("🃏 การเกิด/ฝาก", createMeldTab());
        tabs.addTab("🏆 คะแนน", createScoringTab());
        tabs.addTab("⚡ พิเศษ", createSpecialTab());
    }

    @Override
    protected void setupLayout() {
        setLayout(new BorderLayout(0, 0));
        JPanel header = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 12));
        header.setOpaque(false);
        JLabel title = new JLabel("📖  คู่มือการเล่นไพ่ดัมมี่", JLabel.CENTER);
        title.setFont(new Font("Dialog", Font.BOLD, 26));
        title.setForeground(TEXT_GOLD);
        header.add(title);
        add(header, BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(0, 16, 0, 16));
        center.add(tabs, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        footer.setOpaque(false);
        footer.add(backButton);
        add(footer, BorderLayout.SOUTH);
    }

    private JScrollPane scroll(JTextPane tp) {
        tp.setEditable(false); tp.setOpaque(false);
        tp.setBorder(new EmptyBorder(10, 14, 10, 14));
        JScrollPane sp = new JScrollPane(tp);
        sp.setOpaque(false); sp.getViewport().setOpaque(false);
        sp.setBorder(BorderFactory.createLineBorder(new Color(60,120,60),1));
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    private JScrollPane createOverviewTab() {
        JTextPane tp = new JTextPane(); tp.setContentType("text/html");
        tp.setText(html(
            h2("ไพ่ดัมมี่คืออะไร?") +
            p("ไพ่ดัมมี่ (Dummy) เป็นเกมไพ่ประเภท Rummy นิยมในไทย ใช้ไพ่ 52 ใบ เล่น 2-4 คน " +
              "เป้าหมายคือ <b>เล่นไพ่ในมือให้หมดก่อน</b> โดยการนำออกเป็นกลุ่ม (เกิด) หรือฝากกับกองที่มีอยู่") +
            h2("ลำดับดอกไพ่ (การเรียง)") +
            box("♣ ดอกจิก (Clubs) → ♦ ข้าวหลามตัด (Diamonds) → ♠ โพดำ (Spades) → ♥ โพแดง (Hearts)") +
            h2("ลำดับหน้าไพ่") +
            box("2 → 3 → 4 → 5 → 6 → 7 → 8 → 9 → 10 → J → Q → K → A") +
            p("<b>หมายเหตุ:</b> A อยู่หลัง K เสมอ (Q K A ได้, A 2 3 ไม่ได้)") +
            h2("จุดมุ่งหมาย") +
            ul(new String[]{
                "เล่นไพ่ในมือให้หมดก่อนเป็นคน KNOCKOUT",
                "สะสมคะแนน Meld ให้มากที่สุด",
                "ผู้ที่คะแนนสูงสุดเมื่อจบเกมชนะ"
            })
        ));
        return scroll(tp);
    }

    private JScrollPane createHowToPlayTab() {
        JTextPane tp = new JTextPane(); tp.setContentType("text/html");
        tp.setText(html(
            h2("ขั้นตอนการเล่นในแต่ละเทิร์น") +
            h3("เฟส 1: จั่วไพ่ (บังคับ)") +
            ul(new String[]{
                "<b>คลิกกองหลัก</b> — จั่ว 1 ใบ สามารถทำได้เสมอ",
                "<b>คลิกไพ่ในกองทิ้ง</b> — หยิบไพ่ที่คลิกพร้อมทุกใบที่อยู่บนนั้น " +
                "<b>แต่ต้องเกิดได้ด้วยไพ่นั้น</b> ถ้าเกิดไม่ได้จะหยิบไม่ได้"
            }) +
            h3("เฟส 2: เกิดและฝาก (ไม่บังคับ)") +
            ul(new String[]{
                "เลือกไพ่ 3+ ใบ → กด <b>เกิดไพ่</b>",
                "<b>การเกิดครั้งแรก</b>: ต้องจั่วจากกองทิ้งและใช้ไพ่นั้นในการเกิด",
                "หลังเกิดครั้งแรกแล้ว: เกิดได้เรื่อยๆ ไม่ต้องจั่วจากทิ้งอีก",
                "เลือกไพ่ 1 ใบ → กด <b>ฝากกับกอง</b> → คลิกกองที่ต้องการ " +
                "(กองสีเขียว = ฝากได้, สีแดง = ฝากไม่ได้)"
            }) +
            h3("เฟส 3: ทิ้งไพ่ (บังคับ — จบเทิร์น)") +
            ul(new String[]{
                "เลือกไพ่ 1 ใบ → กด <b>ทิ้งไพ่</b>",
                "ถ้าจั่วจากกองทิ้งแต่เกิดไม่ได้ → ระบบจะคืนไพ่นั้นก่อน แล้วทิ้งใบใหม่",
                "เทิร์นจบทันทีหลังทิ้ง"
            }) +
            h2("กองทิ้ง — รายละเอียด") +
            p("กองทิ้งแสดงทุกใบ ไพ่ขวาสุด = ใบล่าสุด (กรอบทอง) " +
              "คลิกไพ่ใบไหนก็ได้ เพื่อหยิบตั้งแต่ใบนั้นพร้อมทุกใบที่ทับอยู่ " +
              "<b>แต่ต้องเกิดได้ด้วยไพ่ที่คลิก</b>") +
            h2("จบเกม") +
            ul(new String[]{
                "<b>KNOCKOUT</b>: ผู้ที่ไพ่หมดก่อน ชนะ +50 แต้ม คนอื่น -50 แต้ม + ลบแต้มไพ่ในมือ",
                "<b>DECKOUT</b>: ไพ่กองหมด จบทันที ทุกคนลบแต้มไพ่ในมือ ไม่มี KO bonus/penalty"
            })
        ));
        return scroll(tp);
    }

    private JScrollPane createMeldTab() {
        JTextPane tp = new JTextPane(); tp.setContentType("text/html");
        tp.setText(html(
            h2("ประเภทการเกิด") +
            h3("1. ไพ่เรียง (Straight Flush)") +
            p("ไพ่ <b>ดอกเดียวกัน เรียงติดกัน</b> อย่างน้อย 3 ใบ ไม่จำกัดจำนวนสูงสุด") +
            box("ตัวอย่าง:\n" +
                "• 3♣ 4♣ 5♣ (3 ใบ)\n" +
                "• 7♠ 8♠ 9♠ 10♠ J♠ (5 ใบ)\n" +
                "• Q♥ K♥ A♥ (ต่อท้ายด้วย A ได้!)\n" +
                "• A♣ 2♣ 3♣ ❌ (A ห้ามอยู่หน้า 2)") +
            h3("2. ไพ่ตอง (Three/Four of a Kind)") +
            p("ไพ่ <b>หน้าเดียวกัน ต่างดอก</b> 3-4 ใบ") +
            box("ตัวอย่าง:\n" +
                "• 8♣ 8♦ 8♠ (3 ใบ)\n" +
                "• A♣ A♦ A♠ A♥ (4 ใบ ครบดอก)") +
            h2("การฝากไพ่") +
            p("เมื่อมีกองเกิดบนโต๊ะแล้ว สามารถ <b>ฝากไพ่ต่อท้าย</b> ได้ทันทีหลังจั่ว") +
            h3("ฝากกับ Sequence") +
            box("กอง: 3♣ 4♣ 5♣\n" +
                "ฝาก 2♣ → 2♣ 3♣ 4♣ 5♣ ✓ (ต่อหน้า)\n" +
                "ฝาก 6♣ → 3♣ 4♣ 5♣ 6♣ ✓ (ต่อหลัง)\n" +
                "ฝากได้เรื่อยๆ จนถึง A♣ ได้!") +
            h3("ฝากกับ Set") +
            box("กอง: 8♣ 8♦ 8♠ (ตอง 3 ใบ)\n" +
                "ฝาก 8♥ → 8♣ 8♦ 8♠ 8♥ ✓ (ครบ 4 ดอก)\n" +
                "ฝาก 8♣ ❌ (ดอกซ้ำ)\n" +
                "ฝากได้เพิ่มอีก 1 ใบ (ไม่เกิน 4 ใบ)") +
            h3("วิธีฝาก") +
            ol(new String[]{
                "เลือกไพ่ 1 ใบในมือ (คลิก)",
                "กดปุ่ม <b>'ฝากกับกอง'</b>",
                "คลิกกองเกิดที่ต้องการ — <span style='color:#80ff80'>สีเขียว = ฝากได้</span>, <span style='color:#ff8080'>สีแดง = ฝากไม่ได้</span>"
            }) +
            h2("กฎการเกิดครั้งแรก") +
            p("ในแต่ละเกม ถ้าคุณ<b>ยังไม่เคยเกิด</b>: ต้องจั่วจากกองทิ้งก่อน และต้องใช้ไพ่นั้นในการเกิด " +
              "หลังจากเคยเกิดแล้วในเกมนี้ สามารถเกิดได้ทุกเทิร์นโดยไม่ต้องจั่วจากทิ้ง")
        ));
        return scroll(tp);
    }

    private JScrollPane createScoringTab() {
        JTextPane tp = new JTextPane(); tp.setContentType("text/html");
        tp.setText(html(
            h2("คะแนนจากการเกิดไพ่") +
            p("ทุกใบที่เกิดหรือฝากจะได้คะแนนสะสม") +
            scoreTable() +
            h2("โบนัสพิเศษ") +
            h3("🎴 หัวกอง (+50 แต้ม)") +
            p("ไพ่ใบแรกที่เปิดจากกองหลักมาวางกองทิ้ง = <b>หัวกอง</b> " +
              "ใครเกิดหรือฝากไพ่ใบนั้นได้ก่อน บวก +50 แต้ม (ครั้งเดียว)") +
            h3("⚡ สเปโตร (+50 แต้มต่อใบ)") +
            p("ไพ่พิเศษ: <b>2♣</b> และ <b>Q♠</b> มีมูลค่า 50 แต้ม เมื่อเกิดหรือฝากจะขึ้นแสดง SPETRO!") +
            p("ถ้า สเปโตร เป็นหัวกอง → บวก +100 แต้มแทน +50") +
            h2("KNOCKOUT & DECKOUT") +
            h3("🥊 KNOCKOUT") +
            ul(new String[]{
                "ผู้ที่ไพ่หมดก่อน: <b>+50 แต้ม</b>",
                "ผู้ที่โดน KO: <b>-50 แต้ม</b> + ลบแต้มไพ่ที่เหลือในมือ",
                "ถ้าผู้ชนะ KO เป็นคนที่ 1 ในผล → จะมีมงกุฎ 👑"
            }) +
            h3("💀 DECKOUT") +
            ul(new String[]{
                "ไพ่กองหลักหมด → จบทันที",
                "ทุกคนลบแต้มไพ่ที่เหลือในมือ (ไม่มี KO bonus/penalty)"
            }) +
            h2("การตัดสินผู้ชนะ") +
            p("ผู้ที่มีคะแนนสะสมสูงสุดชนะ หน้าผลจะเรียงอันดับ 1-4 ตามคะแนน")
        ));
        return scroll(tp);
    }

    private JScrollPane createSpecialTab() {
        JTextPane tp = new JTextPane(); tp.setContentType("text/html");
        tp.setText(html(
            h2("⚡ ไพ่สเปโตร") +
            p("ไพ่พิเศษ 2 ใบในสำรับ:") +
            box("• 2♣ (สองดอกจิก)\n• Q♠ (ควีนโพดำ)") +
            p("มูลค่า <b>50 แต้ม</b> ต่อใบ (แทน 5 แต้มปกติ) " +
              "เมื่อเกิดหรือฝากจะมีเอฟเฟกต์พิเศษบนหน้าจอ") +
            h2("🎴 ระบบหัวกอง") +
            p("ก่อนเริ่มเกม ไพ่ 1 ใบจะถูกเปิดเป็น <b>หัวกอง</b> (ไพ่ตั้งต้นกองทิ้ง)") +
            ul(new String[]{
                "หัวกองปกติ: ผู้ที่เกิด/ฝากได้ก่อนบวก <b>+50 แต้ม</b>",
                "หัวกองสเปโตร: บวก <b>+100 แต้ม</b>",
                "โบนัสหัวกองได้แค่ <b>ครั้งเดียว</b> ต่อเกม"
            }) +
            h2("🤖 AI Player") +
            p("AI ใช้กฎเดียวกับผู้เล่นทุกอย่าง:") +
            ul(new String[]{
                "AI จะหยิบจากกองทิ้งก็ต่อเมื่อสามารถเกิดได้",
                "AI หยิบเฉพาะไพ่ที่จำเป็น ไม่หยิบเกินความต้องการ",
                "AI ฝากไพ่กับทุกกองเกิดบนโต๊ะหลังจากเกิดแล้ว",
                "ระดับ Easy สุ่มเลือก, Medium/Hard วิเคราะห์ไพ่"
            }) +
            h2("🃏 ปุ่มเรียงไพ่") +
            p("กดปุ่ม <b>'เรียงไพ่'</b> ได้ทุกเวลา ไม่จำกัดจำนวนครั้ง " +
              "จะเรียงตามดอก (♣♦♠♥) จากนั้นตามลำดับ 2→A")
        ));
        return scroll(tp);
    }

    private String html(String body) {
        return "<html><body style='font-family:Dialog;font-size:13px;color:#e8e8e8;background-color:#0d3519;padding:4px;'>"
            + body + "</body></html>";
    }
    private String h2(String t) { return "<h2 style='color:#f5d060;border-bottom:1px solid #3a7a3a;padding-bottom:3px;margin-top:14px;margin-bottom:5px;'>" + t + "</h2>"; }
    private String h3(String t) { return "<h3 style='color:#a0d880;margin-top:9px;margin-bottom:3px;'>" + t + "</h3>"; }
    private String p(String t)  { return "<p style='margin:3px 0 7px 0;line-height:1.65;'>" + t + "</p>"; }
    private String ul(String[] items) {
        StringBuilder sb = new StringBuilder("<ul style='margin:3px 0 7px 16px;line-height:1.7;'>");
        for (String s : items) sb.append("<li>").append(s).append("</li>");
        return sb.append("</ul>").toString();
    }
    private String ol(String[] items) {
        StringBuilder sb = new StringBuilder("<ol style='margin:3px 0 7px 16px;line-height:1.7;'>");
        for (String s : items) sb.append("<li>").append(s).append("</li>");
        return sb.append("</ol>").toString();
    }
    private String box(String t) {
        return "<div style='background:#1a4a28;border:1px solid #4a8a4a;border-radius:4px;padding:7px 12px;"
            + "margin:5px 0;font-family:monospace;color:#c8e8b0;'>" + t.replace("\n","<br>") + "</div>";
    }
    private String scoreTable() {
        return "<table style='width:95%;border-collapse:collapse;margin:7px 0;'>" +
            "<tr style='background:#1e5a2e;'>" +
            "<th style='border:1px solid #3a7a3a;padding:5px 10px;color:#f5d060;'>ไพ่</th>" +
            "<th style='border:1px solid #3a7a3a;padding:5px 10px;color:#f5d060;'>แต้มต่อใบ</th>" +
            "<th style='border:1px solid #3a7a3a;padding:5px 10px;color:#f5d060;'>ตัวอย่าง</th></tr>" +
            "<tr><td style='border:1px solid #3a7a3a;padding:4px 10px;text-align:center;'>A</td>" +
            "<td style='border:1px solid #3a7a3a;padding:4px 10px;text-align:center;color:#ff9966;'><b>15</b></td>" +
            "<td style='border:1px solid #3a7a3a;padding:4px 10px;'>A♣ A♦ A♠ A♥</td></tr>" +
            "<tr style='background:#162e1a;'><td style='border:1px solid #3a7a3a;padding:4px 10px;text-align:center;'>2–9</td>" +
            "<td style='border:1px solid #3a7a3a;padding:4px 10px;text-align:center;color:#88cc88;'><b>5</b></td>" +
            "<td style='border:1px solid #3a7a3a;padding:4px 10px;'>2, 3, 4, 5, 6, 7, 8, 9</td></tr>" +
            "<tr><td style='border:1px solid #3a7a3a;padding:4px 10px;text-align:center;'>10 J Q K</td>" +
            "<td style='border:1px solid #3a7a3a;padding:4px 10px;text-align:center;color:#ffcc66;'><b>10</b></td>" +
            "<td style='border:1px solid #3a7a3a;padding:4px 10px;'>10, J, Q, K</td></tr>" +
            "<tr style='background:#162e1a;'><td style='border:1px solid #3a7a3a;padding:4px 10px;text-align:center;'>2♣ / Q♠</td>" +
            "<td style='border:1px solid #3a7a3a;padding:4px 10px;text-align:center;color:#ffe060;'><b>50 ⚡</b></td>" +
            "<td style='border:1px solid #3a7a3a;padding:4px 10px;'>สเปโตร! (ไพ่พิเศษ)</td></tr>" +
            "</table>";
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        GradientPaint bg = new GradientPaint(0,0,new Color(10,45,20),getWidth(),getHeight(),new Color(5,25,50));
        g2d.setPaint(bg); g2d.fillRect(0,0,getWidth(),getHeight()); g2d.dispose();
        super.paintComponent(g);
    }

    public void addBackListener(ActionListener l) { backButton.addActionListener(l); }
}
