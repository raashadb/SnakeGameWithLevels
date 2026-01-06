import java.awt.Point;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Represents a game level with rocks loaded from a file.
 */
public class Level {

    private int width = 20;

    private int height = 20;

    private List<Point> rocks;

    private Random random = new Random();

    /**
     * Loads the level from a file.
     * 
     * @param levelNumber the level number (1-10)
     */
    public void loadLevel(int levelNumber) {
        rocks = new ArrayList<>();

        File levelsDir = new File("levels");
        if (!levelsDir.exists()) {
            levelsDir = new File("../levels");
        }
        if (!levelsDir.exists()) {
            levelsDir = new File("c:/Users/rasha/Desktop/Rashad ProgTech3/levels");
        }

        File levelFile = new File(levelsDir, "level" + levelNumber + ".txt");

        try (BufferedReader br = new BufferedReader(new FileReader(levelFile))) {
            String line;
            height = 0;
            while ((line = br.readLine()) != null) {
                width = line.length();
                for (int x = 0; x < line.length(); x++) {
                    if (line.charAt(x) == '#') {
                        rocks.add(new Point(x, height));
                    }
                }
                height++;
            }
        } catch (IOException e) {
            width = 20;
            height = 20;
            rocks = new ArrayList<>();
        }
    }

    /**
     * Checks if the given point is a rock.
     * 
     * @param p the point
     * @return true if rock
     */
    public boolean isRock(Point p) {
        return rocks.contains(p);
    }

    /**
     * Checks if the point is out of bounds.
     * 
     * @param p the point
     * @return true if out
     */
    public boolean isOutOfBounds(Point p) {
        return p.x < 0 || p.x >= width || p.y < 0 || p.y >= height;
    }

    /**
     * Gets a random free cell not occupied by rocks or snake.
     * 
     * @param snakeBody the snake's body
     * @return a free point or null if none
     */
    public Point getRandomFreeCell(List<Point> snakeBody) {
        List<Point> freeCells = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Point p = new Point(x, y);
                if (!isRock(p) && !snakeBody.contains(p)) {
                    freeCells.add(p);
                }
            }
        }
        if (freeCells.isEmpty()) {
            return null;
        }
        return freeCells.get(random.nextInt(freeCells.size()));
    }

    /**
     * Gets the width.
     * 
     * @return the width
     */
    public int getWidth() {
        return width;
    }

    /**
     * Gets the height.
     * 
     * @return the height
     */
    public int getHeight() {
        return height;
    }

    /**
     * Gets the rocks.
     * 
     * @return the rocks
     */
    public List<Point> getRocks() {
        return rocks;
    }
}