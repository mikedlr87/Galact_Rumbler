package com.galacta_ru.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public class MenuScreen {
    public void render(Graphics2D g2, int width, int height) {
        g2.setColor(Color.CYAN);
        g2.setFont(new Font("Monospaced", Font.BOLD, 46));
        String title = "GALACT RUMBLER";
        int titleW = g2.getFontMetrics().stringWidth(title);
        g2.drawString(title, (width - titleW) / 2, height / 2 - 60);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Monospaced", Font.PLAIN, 18));
        String controls = "Movimiento: WASD o Flechas  |  Disparar: ESPACIO  |  Pausa: P";
        int ctrlW = g2.getFontMetrics().stringWidth(controls);
        g2.drawString(controls, (width - ctrlW) / 2, height / 2 + 5);

        g2.setColor(Color.YELLOW);
        g2.setFont(new Font("Monospaced", Font.BOLD, 22));
        String startMsg = "PRESIONA ENTER PARA JUGAR";
        int startW = g2.getFontMetrics().stringWidth(startMsg);
        g2.drawString(startMsg, (width - startW) / 2, height / 2 + 65);
    }
}