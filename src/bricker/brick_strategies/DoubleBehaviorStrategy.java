package bricker.brick_strategies;

import bricker.main.BrickerGameManager;
import danogl.GameObject;

/**
 * A strategy that activates two separate strategies when a brick is hit.
 * Used to support compound behaviors such as pucks + turbo.
 *
 * @author mariam
 */
public class DoubleBehaviorStrategy implements CollisionStrategy {

    private final CollisionStrategy first;
    private final CollisionStrategy second;
    private final BrickerGameManager gameManager;


    /**
     * Constructs a DoubleBehaviorStrategy that wraps two sub-strategies.
     *
     * @param first  The first collision strategy to execute.
     * @param second The second collision strategy to execute.
     * @param gameManager The game manager instance used to remove the brick.
     */
    public DoubleBehaviorStrategy(CollisionStrategy first,
                                  CollisionStrategy second,
                                  BrickerGameManager gameManager) {
        this.first = first;
        this.second = second;
        this.gameManager = gameManager;
    }

    @Override
    public void onCollision(GameObject brick, GameObject collider) {
        first.onCollision(brick, collider);
        second.onCollision(brick, collider);

        gameManager.getGameObjects().removeGameObject(brick);
    }
}
