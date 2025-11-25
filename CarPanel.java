import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JComponent;

/**
 * This component draws and animates a single car.
 */
public class CarPanel extends JComponent {

    private Car car1;
    private int x;
    private int y;
    private int delay;
    private CarQueue carQueue;
    private int direction;      // 0 = up, 1 = down, 2 = right, 3 = left

    private static final int STEP = 5;
    private static final int CAR_WIDTH = 60;
    private static final int CAR_HEIGHT = 20;

    public CarPanel(int x1, int y1, int d, CarQueue queue) {
        x = x1;
        y = y1;
        delay = d * 10;         // simple way to vary speed
        car1 = new Car();
        carQueue = queue;
        direction = 2;          // start moving right
    }

    public void startAnimation() {
        class AnimationRunnable implements Runnable {
            public void run() {
                try {
                    while (true) {
                        // Get next direction from the queue
                        Integer dir = carQueue.deleteQueue();
                        if (dir != null) {
                            direction = dir.intValue();
                        }

                        moveCar();
                        repaint();

                        Thread.sleep(delay);
                    }
                } catch (InterruptedException e) {
                    // Stop animation if interrupted
                }
            }
        }

        Runnable r = new AnimationRunnable();
        Thread t = new Thread(r);
        t.start();
    }

    private void moveCar() {
        // Move once in the current direction
        if (direction == 0) {          // up
            y -= STEP;
        } else if (direction == 1) {   // down
            y += STEP;
        } else if (direction == 2) {   // right
            x += STEP;
        } else if (direction == 3) {   // left
            x -= STEP;
        }

        int panelWidth = getWidth();
        int panelHeight = getHeight();

        // If panel not laid out yet, skip boundary logic
        if (panelWidth <= 0 || panelHeight <= 0) {
            return;
        }

        // Left / right boundaries
        if (x < 0) {
            x = 0;
            if (direction == 3) {      // left
                direction = 2;         // go right instead
            }
        } else if (x + CAR_WIDTH > panelWidth) {
            x = panelWidth - CAR_WIDTH;
            if (direction == 2) {      // right
                direction = 3;         // go left instead
            }
        }

        // Top / bottom boundaries
        if (y < 0) {
            y = 0;
            if (direction == 0) {      // up
                direction = 1;         // go down instead
            }
        } else if (y + CAR_HEIGHT > panelHeight) {
            y = panelHeight - CAR_HEIGHT;
            if (direction == 1) {      // down
                direction = 0;         // go up instead
            }
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        car1.draw(g2, x, y);
    }
}
