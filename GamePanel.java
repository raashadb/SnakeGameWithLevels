import java.awt.Color;
import java.awt.Graphics;
import java.awt.Point;
import java.util.List;
import javax.swing.JPanel;

/**
 * Panel for drawing the game grid, snake, rocks, and food.
 */
public class GamePanel extends JPanel {

    private static final int CELL_SIZE = 25;

    private static final int GRID_SIZE = 20;

    private Level level;

    private Snake snake;

    private Point food;

    /**
     * Sets the level.
     * 
     * @param level the level
     */
    public void setLevel(Level level) {
        this.level = level;
    }

    /**
     * Sets the snake.
     * 
     * @param snake the snake
     */
    public void setSnake(Snake snake) {
        this.snake = snake;
    }

    /**
     * Sets the food.
     * 
     * @param food the food
     */
    public void setFood(Point food) {
        this.food = food;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(Color.BLACK);
        for (int i = 0; i <= GRID_SIZE; i++) {
            g.drawLine(i * CELL_SIZE, 0, i * CELL_SIZE, GRID_SIZE * CELL_SIZE);
            g.drawLine(0, i * CELL_SIZE, GRID_SIZE * CELL_SIZE, i * CELL_SIZE);
        }
        g.setColor(Color.GRAY);
        if (level != null) {
            for (Point rock : level.getRocks()) {
                g.fillRect(rock.x * CELL_SIZE, rock.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
            }
        }
        g.setColor(Color.GREEN);
        if (snake != null) {
            for (Point p : snake.getBody()) {
                g.fillRect(p.x * CELL_SIZE, p.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
            }
        }
        g.setColor(Color.RED);
        if (food != null) {
            g.fillOval(food.x * CELL_SIZE, food.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
        }
    }

    public static int getCellSize() {
        return CELL_SIZE;
    }

    public static int getGridSize() {
        return GRID_SIZE;
    }
}