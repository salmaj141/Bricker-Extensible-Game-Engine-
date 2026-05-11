package bricker.gameobjects;

import bricker.movment_strategies.MovmentStrategy;
import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * Paddle is a movable game object controlled via a movement strategy.
 * It is responsible for intercepting the ball and redirecting its path.
 * The paddle's movement is bounded by the game window.
 *
 * @author mariam
 */
public class Paddle extends GameObject {
    private static final float PADDLE_SPEED = 400;
    private final MovmentStrategy movmentStrategy;

    /**
     * Constructs a new Paddle instance.
     *
     * @param topLeftCorner    The position of the paddle on the screen.
     * @param dimensions       The dimensions (width and height) of the paddle.
     * @param renderable       The image/renderable representing the paddle.
     * @param movmentStrategy  A strategy for determining paddle movement.
     */
    public Paddle(Vector2 topLeftCorner,
                  Vector2 dimensions,
                  Renderable renderable,
                  MovmentStrategy movmentStrategy) {
        super(topLeftCorner, dimensions, renderable);
        this.movmentStrategy = movmentStrategy;
    }

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);

        Vector2 movementDir= movmentStrategy.calcMovementDir(this);
        setVelocity(movementDir.mult(PADDLE_SPEED));

    }

    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);

    }
}
