package bricker.brick_strategies;

import bricker.main.BrickerGameManager;
import bricker.gameobjects.Heart;
import danogl.GameObject;
import danogl.gui.ImageReader;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * A strategy that drops a heart from the center of the brick
 * when it is destroyed. The heart restores a lost life if caught
 * by the main paddle.
 *
 * @author salma
 */
public class HeartDropStrategy implements CollisionStrategy {

    private static final float DROP_HEART_FACTOR = 0.5f;
    private final ImageReader imageReader;
    private final BrickerGameManager gameManager;

    /**
     * Constructs a HeartDropStrategy.
     *
     * @param gameManager The game manager instance.
     * @param imageReader Used to load the heart image.
     */
    public HeartDropStrategy(ImageReader imageReader,
                             BrickerGameManager gameManager,
                                Vector2 windowDimensions) {
        this.imageReader = imageReader;
        this.gameManager = gameManager;
    }

    @Override
    public void onCollision(GameObject brick, GameObject collider) {
        Renderable heartImage = imageReader.readImage("assets/heart.png", true);

        Vector2 heartSize = new Vector2(20, 20); // או אותו גודל של לב התצוגה
        Vector2 heartPos = brick.getCenter();

        Heart heart = new Heart(
                heartPos.subtract(heartSize.mult(DROP_HEART_FACTOR)),
                heartSize,
                heartImage,
                gameManager
        );

        gameManager.getGameObjects().addGameObject(heart);
        gameManager.getGameObjects().removeGameObject(brick);
    }
}
