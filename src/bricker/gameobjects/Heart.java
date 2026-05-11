package bricker.gameobjects;

import bricker.main.BrickerGameManager;
import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * A falling heart that restores a lost life if caught by the original paddle.
 * Falls vertically at a fixed speed and is removed if it leaves the screen.
 *
 * @author salma
 */
public class Heart extends GameObject {
    private static final float FALL_SPEED = 100;
    private final BrickerGameManager gameManager;

    /**
     * Constructs a Heart object that falls downward.
     *
     * @param topLeftCorner Initial position.
     * @param dimensions Size of the heart.
     * @param renderable The heart's image.
     * @param gameManager Reference to the game manager.
     */
    public Heart(Vector2 topLeftCorner, Vector2 dimensions,
                 Renderable renderable,
                 BrickerGameManager gameManager) {
        super(topLeftCorner, dimensions, renderable);
        this.gameManager = gameManager;
        setVelocity(new Vector2(0, FALL_SPEED));
        setTag("falling_heart");
    }

    @Override
    public boolean shouldCollideWith(GameObject other) {
        // Only collide with the original paddle
        return "paddle".equals(other.getTag());
    }

    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        if(shouldCollideWith(other)) {
            gameManager.tryAddLife();
            gameManager.getGameObjects().removeGameObject(this);
        }
    }

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        // Remove if falls out of screen
        if(getTopLeftCorner().y() > gameManager.getWindowDimensions().y()) {
            gameManager.getGameObjects().removeGameObject(this);
        }
    }
}