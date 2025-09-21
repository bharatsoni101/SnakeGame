package com.sg;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedList;
import java.util.Random;

/**
 * Simple Snake game using Java Swing.
 * Single-file, Java 21 compatible.
 *
 * Controls:
 *  - Arrow keys or WASD to move
 *  - Space to restart after game over
 *
 * Build:
 *  javac SnakeGame.java
 *  (create jar steps below)
 */
public class SnakeGame extends JPanel implements ActionListener, KeyListener {
    // Game settings
    private static final int TILE_SIZE = 20;
    private static final int GRID_COLS = 30;
    private static final int GRID_ROWS = 24;
    private static final int WIDTH = TILE_SIZE * GRID_COLS;
    private static final int HEIGHT = TILE_SIZE * GRID_ROWS;
    private static final int GAME_SPEED_MS = 90; // lower = faster

    // Snake state
    private final LinkedList<Point> snake = new LinkedList<>();
    private Direction currentDir = Direction.RIGHT;
    private boolean movedSinceTick = true; // prevent reversing in one tick
    private boolean running = false;
    private Point apple;
    private final Random rnd = new Random();
    private int score = 0;

    private final Timer timer;

    public SnakeGame() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        timer = new Timer(GAME_SPEED_MS, this);
        startGame();
    }

    private void startGame() {
        snake.clear();
        // Start snake in middle with length 4
        int startX = GRID_COLS / 2;
        int startY = GRID_ROWS / 2;
        for (int i = 0; i < 4; i++) {
            snake.add(new Point(startX - i, startY));
        }
        currentDir = Direction.RIGHT;
        placeApple();
        score = 0;
        running = true;
        timer.start();
    }

    private void placeApple() {
        while (true) {
            int x = rnd.nextInt(GRID_COLS);
            int y = rnd.nextInt(GRID_ROWS);
            Point p = new Point(x, y);
            if (!snake.contains(p)) {
                apple = p;
                return;
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!running) {
            timer.stop();
            return;
        }
        tick();
        repaint();
    }

    private void tick() {
        // Move head
        Point head = snake.getFirst();
        Point newHead = new Point(head.x + currentDir.dx, head.y + currentDir.dy);

        // Wrap-around edges (optional). If you prefer walls, change to gameOver() on out-of-range.
        if (newHead.x < 0) newHead.x = GRID_COLS - 1;
        if (newHead.x >= GRID_COLS) newHead.x = 0;
        if (newHead.y < 0) newHead.y = GRID_ROWS - 1;
        if (newHead.y >= GRID_ROWS) newHead.y = 0;

        // Check collision with self
        if (snake.contains(newHead)) {
            gameOver();
            return;
        }

        snake.addFirst(newHead);

        // Eat apple?
        if (newHead.equals(apple)) {
            score += 10;
            placeApple();
        } else {
            // remove tail
            snake.removeLast();
        }

        movedSinceTick = true;
    }

    private void gameOver() {
        running = false;
        timer.stop();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Draw grid (optional subtle lines)
        g.setColor(Color.DARK_GRAY);
        for (int x = 0; x <= WIDTH; x += TILE_SIZE) g.drawLine(x, 0, x, HEIGHT);
        for (int y = 0; y <= HEIGHT; y += TILE_SIZE) g.drawLine(0, y, WIDTH, y);

        // Draw apple
        g.setColor(Color.RED);
        g.fillOval(apple.x * TILE_SIZE + 2, apple.y * TILE_SIZE + 2, TILE_SIZE - 4, TILE_SIZE - 4);

        // Draw snake
        g.setColor(Color.GREEN);
        boolean head = true;
        for (Point p : snake) {
            if (head) {
                g.setColor(new Color(0, 180, 0));
                g.fillRect(p.x * TILE_SIZE, p.y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                head = false;
                g.setColor(Color.GREEN);
            } else {
                g.fillRect(p.x * TILE_SIZE + 1, p.y * TILE_SIZE + 1, TILE_SIZE - 2, TILE_SIZE - 2);
            }
        }

        // Score
        g.setColor(Color.WHITE);
        g.setFont(g.getFont().deriveFont(Font.BOLD, 16f));
        g.drawString("Score: " + score, 8, 20);

        // Game over message
        if (!running) {
            g.setColor(new Color(255, 255, 255, 220));
            g.fillRect(WIDTH / 4, HEIGHT / 3, WIDTH / 2, HEIGHT / 4);
            g.setColor(Color.BLACK);
            g.setFont(g.getFont().deriveFont(Font.BOLD, 28f));
            drawCenteredString(g, "GAME OVER", new Rectangle(WIDTH / 4, HEIGHT / 3, WIDTH / 2, HEIGHT / 4), g.getFont());
            g.setFont(g.getFont().deriveFont(Font.PLAIN, 16f));
            drawCenteredString(g, "Press SPACE to restart", new Rectangle(WIDTH / 4, HEIGHT / 2 + 10, WIDTH / 2, 40), g.getFont());
        }
    }

    private static void drawCenteredString(Graphics g, String text, Rectangle rect, Font font) {
        FontMetrics metrics = g.getFontMetrics(font);
        int x = rect.x + (rect.width - metrics.stringWidth(text)) / 2;
        int y = rect.y + ((rect.height - metrics.getHeight()) / 2) + metrics.getAscent();
        g.setFont(font);
        g.drawString(text, x, y);
    }

    // Key handling
    @Override
    public void keyPressed(KeyEvent e) {
        if (!running && e.getKeyCode() == KeyEvent.VK_SPACE) {
            startGame();
            return;
        }
        if (!movedSinceTick) return; // prevent multiple direction changes before move

        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> {
                if (currentDir != Direction.RIGHT) currentDir = Direction.LEFT;
                movedSinceTick = false;
            }
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> {
                if (currentDir != Direction.LEFT) currentDir = Direction.RIGHT;
                movedSinceTick = false;
            }
            case KeyEvent.VK_UP, KeyEvent.VK_W -> {
                if (currentDir != Direction.DOWN) currentDir = Direction.UP;
                movedSinceTick = false;
            }
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> {
                if (currentDir != Direction.UP) currentDir = Direction.DOWN;
                movedSinceTick = false;
            }
        }
    }

    // Unused but required by KeyListener
    @Override public void keyTyped(KeyEvent e) {}
    @Override public void keyReleased(KeyEvent e) {}

    // Entry point - creates the window
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Snake - Java Swing");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            SnakeGame game = new SnakeGame();
            frame.add(game);
            frame.pack();
            frame.setResizable(false);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    // Direction helper enum
    private enum Direction {
        UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0);
        final int dx, dy;
        Direction(int dx, int dy) { this.dx = dx; this.dy = dy; }
    }
}
