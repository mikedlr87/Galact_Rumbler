package com.galacta_ru.core;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class InputHandler implements KeyListener {
    private boolean leftPressed;
    private boolean rightPressed;
    private boolean upPressed;
    private boolean downPressed;
    private boolean shootPressed;
    private boolean enterPressed;
    private boolean pausePressed;

    private boolean pauseJustToggled;
    private boolean enterJustPressed;

    @Override
    public void keyTyped(KeyEvent e) {
        // No requerido
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        switch (code) {
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> leftPressed = true;
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> rightPressed = true;
            case KeyEvent.VK_UP, KeyEvent.VK_W -> upPressed = true;
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> downPressed = true;
            case KeyEvent.VK_SPACE -> shootPressed = true;
            case KeyEvent.VK_ENTER -> {
                if (!enterPressed) {
                    enterJustPressed = true;
                }   enterPressed = true;
            }
            case KeyEvent.VK_P, KeyEvent.VK_ESCAPE -> {
                if (!pausePressed) {
                    pauseJustToggled = true;
                }   pausePressed = true;
            }
            default -> {
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        switch (code) {
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> leftPressed = false;
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> rightPressed = false;
            case KeyEvent.VK_UP, KeyEvent.VK_W -> upPressed = false;
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> downPressed = false;
            case KeyEvent.VK_SPACE -> shootPressed = false;
            case KeyEvent.VK_ENTER -> enterPressed = false;
            case KeyEvent.VK_P, KeyEvent.VK_ESCAPE -> pausePressed = false;
            default -> {
            }
        }
    }

    public boolean isLeftPressed() {
        return leftPressed;
    }

    public boolean isRightPressed() {
        return rightPressed;
    }

    public boolean isUpPressed() {
        return upPressed;
    }

    public boolean isDownPressed() {
        return downPressed;
    }

    public boolean isShootPressed() {
        return shootPressed;
    }

    public boolean consumeEnterJustPressed() {
        boolean val = enterJustPressed;
        enterJustPressed = false;
        return val;
    }

    public boolean consumePauseJustToggled() {
        boolean val = pauseJustToggled;
        pauseJustToggled = false;
        return val;
    }
}