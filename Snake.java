import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the snake with its body and direction.
 */
public class Snake {

    private List<Point> body;

    private Direction direction;

    /**
     * Initializes the snake with length 2 at the center.
     * 
     * @param centerX    center x
     * @param centerY    center y
     * @param initialDir direction
     */
    public void init(int centerX, int centerY, Direction initialDir) {
        body = new ArrayList<>();
        body.add(new Point(centerX, centerY));
        Point tail = new Point(centerX, centerY);
        switch (initialDir) {
            case UP:
                tail.y++;
                break;
            case DOWN:
                tail.y--;
                break;
            case LEFT:
                tail.x++;
                break;
            case RIGHT:
                tail.x--;
                break;
        }
        body.add(tail);
        direction = initialDir;
    }

    /**
     * Moves the snake in the current direction.
     * 
     * @param grow whether to grow
     * @return the new head position
     */
    public Point move(boolean grow) {
        Point head = body.get(0);
        Point newHead = new Point(head);
        switch (direction) {
            case UP:
                newHead.y--;
                break;
            case DOWN:
                newHead.y++;
                break;
            case LEFT:
                newHead.x--;
                break;
            case RIGHT:
                newHead.x++;
                break;
        }
        body.add(0, newHead);
        if (!grow) {
            body.remove(body.size() - 1);
        }
        return newHead;
    }

    /**
     * Checks if the snake collides with itself.
     * We check if newHead appears anywhere else in the body index 1+.
     * 
     * @param newHead the new head position
     * @return true if collision
     */
    public boolean selfCollision(Point newHead) {
        for (int i = 1; i < body.size(); i++) {
            if (body.get(i).equals(newHead)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Sets the direction if not opposite.
     * 
     * @param newDir the new direction
     */
    public void setDirection(Direction newDir) {
        if (body.size() > 1) {
            Point head = body.get(0);
            Point neck = body.get(1);
            if ((newDir == Direction.UP && neck.y < head.y) ||
                    (newDir == Direction.DOWN && neck.y > head.y) ||
                    (newDir == Direction.LEFT && neck.x < head.x) ||
                    (newDir == Direction.RIGHT && neck.x > head.x)) {
                return; // opposite, ignore
            }
        }
        direction = newDir;
    }

    public List<Point> getBody() {
        return body;
    }

    public Point getHead() {
        return body.get(0);
    }
}