package bricker.gameobjects;

import bricker.main.BrickerGameManager;
import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.Sound;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * Puck is a secondary ball that appears as part of a special behavior.
 * It behaves like a normal ball, bouncing off objects, and is removed
 * if it goes off-screen.
 *
 * @author salma
 */
public class Puck extends GameObject {

    /** Size ratio relative to the main ball. */
    public static final float PUCK_SIZE_RATIO = 0.75f;

    private final BrickerGameManager gameManager;
    private final Sound collisionsound;


    /**
     * Constructs a new Puck instance.
     *
     * @param topLeftCorner    Initial position of the puck.
     * @param dimensions       Size of the puck.
     * @param renderable       Visual representation of the puck.
     * @param gameManager      Reference to the game manager.
     * @param collisionsound   Sound to play on collision.
     */
    public Puck(Vector2 topLeftCorner, Vector2 dimensions,
                Renderable renderable,
                BrickerGameManager gameManager, Sound collisionsound) {
        super(topLeftCorner, dimensions, renderable);
        this.gameManager = gameManager;
        this.collisionsound = collisionsound;
        this.setTag("puck");
    }

    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);

        // if the ball go outside the board - remove
        if (getTopLeftCorner().y() > gameManager.getWindowDimensions().y() ||
                getTopLeftCorner().y() < 0 ||
                getTopLeftCorner().x() < 0 ||
                getTopLeftCorner().x() > gameManager.getWindowDimensions().x()) {
            gameManager.getGameObjects().removeGameObject(this);

        }
    }

    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);
        Vector2 normal = collision.getNormal();
        Vector2 newVelocity = getVelocity().flipped(normal);
        setVelocity(newVelocity);
        collisionsound.play();
    }
}