
package bricker.gameobjects;

import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.collisions.Layer;
import danogl.gui.rendering.TextRenderable;
import danogl.util.Vector2;

import java.awt.*;

/**
 * HeartDisplayText shows the number of lives left as text (e.g., "3"),
 * with dynamic color changes to reflect danger levels.
 *
 * @author mariam
 */
public class HeartDisplayText {


    private static final Vector2 DISPLAY_SIZE = new Vector2(50, 30);
    private int maxHearts = 4;
    private final GameObject textObject;
    private final TextRenderable textRenderable;

    /**
     * Constructs a text-based heart display.
     *
     * @param gameObjects   Game object collection to add the text to.
     * @param position      Position on screen.
     * @param initialLives  Initial value to show.
     */
    public HeartDisplayText(GameObjectCollection gameObjects, Vector2 position, int initialLives) {
        this.textRenderable = new TextRenderable(String.valueOf(initialLives));
        updateColor(initialLives);
        this.textObject = new GameObject(position, DISPLAY_SIZE, textRenderable);
        gameObjects.addGameObject(textObject, Layer.UI);
    }

    /**
     * Updates the text and color to reflect current lives.
     *
     * @param lives New number of lives.
     */
    public void updateLives(int lives) {
        lives = Math.min(lives, maxHearts);
        lives = Math.max(0, lives);

        textRenderable.setString(String.valueOf(lives));
        updateColor(lives);
    }



    /**
     * Updates the text color based on lives remaining
     */
    private void updateColor(int lives) {
        if (lives >= 3) {
            textRenderable.setColor(Color.GREEN);
        }
        else if (lives == 2) {
            textRenderable.setColor(Color.YELLOW);
        }
        else {
            textRenderable.setColor(Color.RED);
        }
    }

    /**
     * Sets a new maximum number of lives.
     *
     * @param maxHearts New max.
     */
    public void setMaxHearts(int maxHearts) {
        this.maxHearts = maxHearts;
    }
}