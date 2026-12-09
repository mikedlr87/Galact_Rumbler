package com.galacta_ru;

import com.galacta_ru.core.GameEngine;
import com.galacta_ru.core.GamePanel;
import com.galacta_ru.core.InputHandler;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static final int WIDTH = 800;
    public static final int HEIGHT = 600;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Galact Rumbler");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);

            InputHandler inputHandler = new InputHandler();
            GameEngine engine = new GameEngine(WIDTH, HEIGHT, inputHandler);
            GamePanel panel = new GamePanel(engine, inputHandler);

            frame.add(panel);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            engine.start();
            panel.startRenderLoop();
        });
    }
}