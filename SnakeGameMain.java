import java.awt.BorderLayout;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Random;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;

/**
 * Main class for the Snake game.
 * Creates the game window, handles input, and manages game state.
 */
public class SnakeGameMain extends JFrame {

    private GamePanel gamePanel;
    private Level level;
    private Snake snake;
    private Point food;
    private int score = 0;
    private int time = 0;
    private int currentLevel = 1;
    private JLabel levelLabel;
    private JLabel timeLabel;
    private JLabel scoreLabel;
    private Timer gameTimer;
    private Timer timeTimer;
    private DatabaseManager dbManager;
    private Random random = new Random();
    private boolean gameStarted = false;

    /**
     * Sets up the game window, menu, and key bindings.
     */
    public SnakeGameMain() {
        dbManager = new DatabaseManager();
        dbManager.createTableIfNotExists();

        setTitle("Snake Game - Desert");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");

        JMenuItem restartItem = new JMenuItem("Restart");
        restartItem.addActionListener(e -> restartGame());

        JMenuItem highscoresItem = new JMenuItem("Highscores");
        highscoresItem.addActionListener(e -> showHighscores());

        fileMenu.add(restartItem);
        fileMenu.add(highscoresItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);

        JPanel statusPanel = new JPanel();
        levelLabel = new JLabel("Level: 1");
        timeLabel = new JLabel("Time: 0");
        scoreLabel = new JLabel("Score: 0");
        statusPanel.add(levelLabel);
        statusPanel.add(new JLabel("  |  "));
        statusPanel.add(timeLabel);
        statusPanel.add(new JLabel("  |  "));
        statusPanel.add(scoreLabel);
        add(statusPanel, BorderLayout.NORTH);

        gamePanel = new GamePanel();
        add(gamePanel, BorderLayout.CENTER);
        gamePanel.setFocusable(true);

        setupKeyBindings();

        gameTimer = new Timer(150, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (gameStarted) {
                    gameLoop();
                }
            }
        });

        timeTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (gameStarted) {
                    time++;
                    timeLabel.setText("Time: " + time);
                }
            }
        });

        restartGame();

        setSize(GamePanel.getGridSize() * GamePanel.getCellSize() + 50,
                GamePanel.getGridSize() * GamePanel.getCellSize() + 100);
        setVisible(true);
        gamePanel.requestFocusInWindow();
    }

    /**
     * Sets up keyboard bindings for snake movement.
     */
    private void setupKeyBindings() {
        gamePanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_W, 0), "up");
        gamePanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "up");
        gamePanel.getActionMap().put("up", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleDirectionChange(Direction.UP);
            }
        });

        gamePanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_S, 0), "down");
        gamePanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "down");
        gamePanel.getActionMap().put("down", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleDirectionChange(Direction.DOWN);
            }
        });

        gamePanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_A, 0), "left");
        gamePanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "left");
        gamePanel.getActionMap().put("left", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleDirectionChange(Direction.LEFT);
            }
        });

        gamePanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_D, 0), "right");
        gamePanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "right");
        gamePanel.getActionMap().put("right", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleDirectionChange(Direction.RIGHT);
            }
        });
    }

    /**
     * Handles direction change and starts the game on first keypress.
     * 
     * @param dir the new direction
     */
    private void handleDirectionChange(Direction dir) {
        if (snake == null)
            return;

        if (!gameStarted) {
            gameStarted = true;
            timeLabel.setText("Time: 0");
        }
        snake.setDirection(dir);
    }

    /**
     * Starts or restarts the game.
     */
    private void restartGame() {
        gameTimer.stop();
        timeTimer.stop();

        gameStarted = false;

        currentLevel = random.nextInt(10) + 1;
        level = new Level();
        level.loadLevel(currentLevel);
        gamePanel.setLevel(level);
        levelLabel.setText("Level: " + currentLevel);

        snake = new Snake();
        Direction[] dirs = Direction.values();
        Direction initDir = dirs[random.nextInt(dirs.length)];
        snake.init(GamePanel.getGridSize() / 2, GamePanel.getGridSize() / 2, initDir);
        gamePanel.setSnake(snake);

        placeFood();

        score = 0;
        time = 0;
        scoreLabel.setText("Score: " + score);
        timeLabel.setText("Press WASD to start");

        gameTimer.start();
        timeTimer.start();

        gamePanel.repaint();
        gamePanel.requestFocusInWindow();
    }

    /**
     * Places food at a random free cell.
     */
    private void placeFood() {
        food = level.getRandomFreeCell(snake.getBody());
        gamePanel.setFood(food);
    }

    /**
     * The main game loop. Called by the game timer.
     * Moves the snake, checks collisions, and updates score.
     */
    private void gameLoop() {
        boolean grow = false;
        if (snake.getHead().equals(food)) {
            grow = true;
            score++;
            scoreLabel.setText("Score: " + score);
            placeFood();
        }

        Point newHead = snake.move(grow);

        if (level.isOutOfBounds(newHead) || level.isRock(newHead) || snake.selfCollision(newHead)) {
            gameOver();
            return;
        }

        gamePanel.repaint();
    }

    /**
     * Handles game over. Shows popup to save score and asks to play again.
     */
    private void gameOver() {
        gameTimer.stop();
        timeTimer.stop();

        String name = JOptionPane.showInputDialog(this,
                "Game Over!\nLevel: " + currentLevel + "\nScore: " + score + "\nTime: " + time
                        + " seconds\n\nEnter your name:");

        if (name != null && !name.trim().isEmpty()) {
            dbManager.insertScore(name.trim(), score);
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Play again?", "Game Over", JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            restartGame();
        }
    }

    /**
     * Shows the top 10 highscores from the database.
     */
    private void showHighscores() {
        List<ScoreEntry> top10 = dbManager.getTop10Scores();
        StringBuilder sb = new StringBuilder("Top 10 Highscores:\n\n");

        if (top10.isEmpty()) {
            sb.append("No scores yet!");
        } else {
            for (int i = 0; i < top10.size(); i++) {
                ScoreEntry entry = top10.get(i);
                sb.append((i + 1)).append(". ")
                        .append(entry.getName()).append(" - ")
                        .append(entry.getScore()).append(" points\n");
            }
        }

        JOptionPane.showMessageDialog(this, sb.toString(), "Highscores", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        new SnakeGameMain();
    }
}
