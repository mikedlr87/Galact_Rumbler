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
        if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) {
            leftPressed = true;
        } else if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) {
            rightPressed = true;
        } else if (code == KeyEvent.VK_UP || code == KeyEvent.VK_W) {
            upPressed = true;
        } else if (code == KeyEvent.VK_DOWN || code == KeyEvent.VK_S) {
            downPressed = true;
        } else if (code == KeyEvent.VK_SPACE) {
            shootPressed = true;
        } else if (code == KeyEvent.VK_ENTER) {
            if (!enterPressed) {
                enterJustPressed = true;
            }
            enterPressed = true;
        } else if (code == KeyEvent.VK_P || code == KeyEvent.VK_ESCAPE) {
            if (!pausePressed) {
                pauseJustToggled = true;
            }
            pausePressed = true;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) {
            leftPressed = false;
        } else if (code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) {
            rightPressed = false;
        } else if (code == KeyEvent.VK_UP || code == KeyEvent.VK_W) {
            upPressed = false;
        } else if (code == KeyEvent.VK_DOWN || code == KeyEvent.VK_S) {
            downPressed = false;
        } else if (code == KeyEvent.VK_SPACE) {
            shootPressed = false;
        } else if (code == KeyEvent.VK_ENTER) {
            enterPressed = false;
        } else if (code == KeyEvent.VK_P || code == KeyEvent.VK_ESCAPE) {
            pausePressed = false;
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