package bricker.gameobjects;

import bricker.main.BrickerGameManager;
import bricker.movment_strategies.MovmentStrategy;
import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

/**
 * Represents a second paddle added to the game for limited time or hits.
 * The extra paddle disappears after being hit 4 times by ball or puck.
 *
 * @author mariam
 */
public class ExtraPaddle extends Paddle {
    private static final int MAX_HITS = 4;
    private int hitCounter = 0;

    private final BrickerGameManager gameManager;

    /**
     * Constructs a new ExtraPaddle.
     *
     * @param position Starting position.
     * @param dimensions Size of the paddle.
     * @param renderable Visual representation.
     * @param strategy Movement strategy.
     * @param gameManager Reference to the game manager.
     */
    public ExtraPaddle(Vector2 position, Vector2 dimensions, Renderable renderable,
                       MovmentStrategy strategy,
                       BrickerGameManager gameManager) {
        super(position, dimensions, renderable, strategy);
        this.gameManager = gameManager;
        this.setTag("extra_paddle");
    }

    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);

        String tag = other.getTag();
        if (tag != null && (tag.contains("ball") || tag.contains("puck"))) {
            hitCounter++;
            if (hitCounter >= MAX_HITS) {
                gameManager.getGameObjects().removeGameObject(this);
                gameManager.setExtraPaddle(null);
            }
        }
    }
}
