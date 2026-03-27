package com.dummygame.model;

/**
 * Interface: GameObserver
 * หลักการ OOP: Interface Class (Observer Pattern)
 * ใช้สำหรับแจ้งเตือนเมื่อสถานะเกมเปลี่ยนแปลง
 */
public interface GameObserver {
    void onGameStateChanged(String event, Object data);
    void onTurnChanged(Player currentPlayer);
    void onGameOver(Player winner);
}
