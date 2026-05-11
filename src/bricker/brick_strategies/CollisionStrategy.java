package bricker.brick_strategies;

import danogl.GameObject;

/**
 * An interface representing a brick collision strategy.
 * Every class implementing this interface defines behavior
 * when a ball collides with a brick.
 *
 * @author mariam
 */
public interface CollisionStrategy {

    /**
     * Executes a behavior when a brick is collided with.
     *
     * @param other The brick that was hit.
     * @param collision The object that hit the brick.
     */
    void onCollision(GameObject other, GameObject collision);
}
