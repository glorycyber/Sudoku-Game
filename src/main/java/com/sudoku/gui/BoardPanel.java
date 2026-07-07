package com.sudoku.gui;

import com.sudoku.Cell;
import com.sudoku.GameBoard;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * GUI panel for rendering and interacting with the Sudoku board.
 */
public class BoardPanel extends JPanel {
    private GameBoard gameBoard;
    private ColorTheme colorTheme;
    private Cell selectedCell;
    private static final int CELL_SIZE = 50;
    private static final int GRID_SIZE = 9;

    public BoardPanel(GameBoard gameBoard) {
        this.gameBoard = gameBoard;
        this.colorTheme = ColorTheme.LIGHT;
        this.selectedCell = null;

        setPreferredSize(new Dimension(CELL_SIZE * GRID_SIZE, CELL_SIZE * GRID_SIZE));
        setBackground(colorTheme.getCellBackground());
        setFocusable(true);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleCellClick(e);
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKeyPress(e);
            }
        });
    }

    private void handleCellClick(MouseEvent e) {
        int col = e.getX() / CELL_SIZE;
        int row = e.getY() / CELL_SIZE;

        if (row >= 0 && row < GRID_SIZE && col >= 0 && col < GRID_SIZE) {
            Cell clickedCell = gameBoard.getCell(row, col);
            if (!clickedCell.isGiven()) {
                selectedCell = clickedCell;
                repaint();
                requestFocus();
            }
        }
    }

    private void handleKeyPress(KeyEvent e) {
        if (selectedCell == null || selectedCell.isGiven()) {
            return;
        }

        if (e.getKeyCode() >= KeyEvent.VK_1 && e.getKeyCode() <= KeyEvent.VK_9) {
            int num = e.getKeyCode() - KeyEvent.VK_0;
            if (gameBoard.isValid(selectedCell.getRow(), selectedCell.getCol(), num)) {
                selectedCell.setValue(num);
                repaint();
            } else {
                Toolkit.getDefaultToolkit().beep();
            }
        } else if (e.getKeyCode() == KeyEvent.VK_0 || e.getKeyCode() == KeyEvent.VK_DELETE || e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
            selectedCell.setValue(0);
            repaint();
        } else if (e.getKeyCode() == KeyEvent.VK_UP) {
            moveSelection(selectedCell.getRow() - 1, selectedCell.getCol());
        } else if (e.getKeyCode() == KeyEvent.VK_DOWN) {
            moveSelection(selectedCell.getRow() + 1, selectedCell.getCol());
        } else if (e.getKeyCode() == KeyEvent.VK_LEFT) {
            moveSelection(selectedCell.getRow(), selectedCell.getCol() - 1);
        } else if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
            moveSelection(selectedCell.getRow(), selectedCell.getCol() + 1);
        }
    }

    private void moveSelection(int row, int col) {
        if (row >= 0 && row < GRID_SIZE && col >= 0 && col < GRID_SIZE) {
            Cell newCell = gameBoard.getCell(row, col);
            if (!newCell.isGiven()) {
                selectedCell = newCell;
                repaint();
            }
        }
    }

    public void setColorTheme(ColorTheme theme) {
        this.colorTheme = theme;
        setBackground(colorTheme.getCellBackground());
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        drawCells(g2d);
        drawGrid(g2d);
    }

    private void drawCells(Graphics2D g) {
        Cell[][] board = gameBoard.getBoard();

        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                Cell cell = board[row][col];
                int x = col * CELL_SIZE;
                int y = row * CELL_SIZE;

                // Draw cell background
                if (selectedCell != null && cell == selectedCell) {
                    g.setColor(colorTheme.getSelectedCellBackground());
                } else if (cell.isGiven()) {
                    g.setColor(colorTheme.getGivenCellBackground());
                } else {
                    g.setColor(colorTheme.getCellBackground());
                }

                g.fillRect(x, y, CELL_SIZE, CELL_SIZE);

                // Draw cell value
                if (cell.getValue() != 0) {
                    g.setColor(colorTheme.getTextColor());
                    g.setFont(new Font("Arial", Font.BOLD, 24));
                    String text = String.valueOf(cell.getValue());
                    FontMetrics fm = g.getFontMetrics();
                    int textX = x + (CELL_SIZE - fm.stringWidth(text)) / 2;
                    int textY = y + ((CELL_SIZE - fm.getHeight()) / 2) + fm.getAscent();
                    g.drawString(text, textX, textY);
                }
            }
        }
    }

    private void drawGrid(Graphics2D g) {
        g.setStroke(new BasicStroke(1));

        // Draw thin grid lines
        g.setColor(colorTheme.getGridColor());
        for (int i = 0; i <= GRID_SIZE; i++) {
            g.drawLine(i * CELL_SIZE, 0, i * CELL_SIZE, GRID_SIZE * CELL_SIZE);
            g.drawLine(0, i * CELL_SIZE, GRID_SIZE * CELL_SIZE, i * CELL_SIZE);
        }

        // Draw thick grid lines for 3x3 boxes
        g.setStroke(new BasicStroke(3));
        g.setColor(colorTheme.getBoldGridColor());
        for (int i = 0; i <= GRID_SIZE; i += 3) {
            g.drawLine(i * CELL_SIZE, 0, i * CELL_SIZE, GRID_SIZE * CELL_SIZE);
            g.drawLine(0, i * CELL_SIZE, GRID_SIZE * CELL_SIZE, i * CELL_SIZE);
        }
    }

    public void resetSelection() {
        selectedCell = null;
        repaint();
    }
}
