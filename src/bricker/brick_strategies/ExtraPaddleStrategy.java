
package bricker.brick_strategies;

import bricker.main.BrickerGameManager;
import bricker.gameobjects.ExtraPaddle;
import bricker.movment_strategies.UserMovmentStrategy;
import danogl.GameObject;
import danogl.collisions.Layer;
import danogl.gui.ImageReader;
import danogl.gui.UserInputListener;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * A strategy that creates an extra paddle when the brick is hit.
 * Only one extra paddle can exist at a time, and it disappears after 4 hits.
 *
 * @author salma
 */
public class ExtraPaddleStrategy implements CollisionStrategy {
    private final CollisionStrategy toWrap;
    private final Vector2 windowDimensions;
    private final ImageReader imageReader;
    private final UserInputListener inputListener;
    private final Vector2 paddleSize;
    private final BrickerGameManager gameManager;

    /**
     * Constructs a new ExtraPaddleStrategy that wraps another strategy and adds an extra paddle.
     *
     * @param toWrap The inner strategy to execute before spawning the extra paddle.
     * @param windowDimensions The dimensions of the game window.
     * @param imageReader Used to load the paddle image.
     * @param inputListener User input handler for paddle control.
     * @param paddleSize The size of the paddle to spawn.
     * @param gameManager The main game manager.
     */
    public ExtraPaddleStrategy(CollisionStrategy toWrap,
                               Vector2 windowDimensions, ImageReader imageReader,
                               UserInputListener inputListener, Vector2 paddleSize,
                               BrickerGameManager gameManager) {
        this.toWrap = toWrap;
        this.windowDimensions = windowDimensions;
        this.imageReader = imageReader;
        this.inputListener = inputListener;
        this.paddleSize = paddleSize;
        this.gameManager = gameManager;
    }

    @Override
    public void onCollision(GameObject thisObj, GameObject otherObj) {
        toWrap.onCollision(thisObj, otherObj);

        if (gameManager.hasExtraPaddle()) return;

        Renderable paddleRenderable = imageReader.readImage("assets/paddle.png", true);
        Vector2 spawnPos = new Vector2(
                windowDimensions.x() / 2 - paddleSize.x() / 2,
                windowDimensions.y() / 2
        );

        ExtraPaddle extraPaddle = new ExtraPaddle(
                spawnPos,
                paddleSize,
                paddleRenderable,
                new UserMovmentStrategy(inputListener, windowDimensions),
                gameManager
        );

        gameManager.getGameObjects().addGameObject(extraPaddle, Layer.DEFAULT);
        gameManager.setExtraPaddle(extraPaddle);
    }
}
