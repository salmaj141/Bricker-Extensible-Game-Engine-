
package bricker.gameobjects;

import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.collisions.Layer;
import danogl.gui.rendering.ImageRenderable;
import danogl.util.Vector2;

/**
 * HeartDisplay is responsible for visually displaying the player's remaining lives
 * using a row of heart images aligned on the screen.
 * It supports updating, clamping, and expanding max heart display dynamically.
 *
 * @author salma
 */
public class HeartDisplay extends GameObject {

    /**
     * The default size (width and height) in pixels of a single heart icon
     * in the visual display.
     */
    public static final float HEART_SIZE = 30f;

    /**
     * The horizontal space in pixels between each heart icon
     * when laid out in the heart display bar.
     */
    private static final float HEART_GAP = 5f;

    private final GameObjectCollection gameObjects;
    private GameObject[] hearts;
    private final ImageRenderable heartImage;
    private final Vector2 startPosition;
    private int currentLives;
    private int maxLives;

    /**
     * Constructs a new HeartDisplay instance.
     *
     * @param gameObjects    Game object collection to add/remove hearts.
     * @param startPosition  Starting position for heart display.
     * @param heartImage     Image used for hearts.
     * @param initialLives   Initial lives to display.
     * @param maxLives       Maximum number of lives to support.
     */
    public HeartDisplay(GameObjectCollection gameObjects,
                        Vector2 startPosition,
                        ImageRenderable heartImage,
                        int initialLives,
                        int maxLives) {
        super(startPosition, calculateTotalWidth(maxLives), null);
        this.gameObjects = gameObjects;
        this.startPosition = startPosition;
        this.heartImage = heartImage;
        this.currentLives = initialLives;// == 3
        this.maxLives = maxLives;
        this.hearts = new GameObject[maxLives];
        initializeHearts(initialLives); // ← נעביר כמה לבבות להציג
    }


    /**
     * Calculates total width needed for all hearts
     */
    private static Vector2 calculateTotalWidth(int lives) {
        return Vector2.of(lives * (HEART_SIZE + HEART_GAP) - HEART_GAP, HEART_SIZE);
    }

    /**
     * Initializes heart GameObjects
     */
    private void initializeHearts(int visableHearts) {
        for (int i = 0; i < visableHearts; i++) {
            createHeart(i);
        }
    }

    /**
     * Creates a single heart at specified index
     */
    private void createHeart(int index) {
        Vector2 position = calculateHeartPosition(index);
        hearts[index] = new GameObject(position, Vector2.of(HEART_SIZE, HEART_SIZE), heartImage);
        gameObjects.addGameObject(hearts[index], Layer.UI);
    }

    /**
     * Calculates position for heart at given index
     */
    private Vector2 calculateHeartPosition(int index) {
        return startPosition.add(Vector2.of(index * (HEART_SIZE + HEART_GAP), 0));
    }

    /**
     * Updates display to show current lives
     * @param remainingLives New number of lives to display
     */
    public void updateHearts(int remainingLives) {

        // Clamp lives to allowed range
        for (int i = 0; i < maxLives; i++) {
            if (i < remainingLives) {
                if (hearts[i] == null) {
                    createHeart(i);
                }
            } else {
                if (hearts[i] != null) {
                    gameObjects.removeGameObject(hearts[i], Layer.UI);
                    hearts[i] = null;
                }
            }
        }
        this.currentLives = remainingLives;
    }


    /**
     * Updates maximum number of hearts that can be displayed
     * @param newMaxLives New maximum lives value
     */
    public void setMaxHearts(int newMaxLives) {
        if (newMaxLives <= maxLives) return;

        GameObject[] newHearts = new GameObject[newMaxLives];
        System.arraycopy(hearts, 0, newHearts, 0, maxLives);

        for (int i = maxLives; i < newMaxLives; i++) {
            createHeart(i);
            newHearts[i] = hearts[i];
        }

        this.hearts = newHearts;
        this.maxLives = newMaxLives;
        setDimensions(calculateTotalWidth(newMaxLives));
    }


}