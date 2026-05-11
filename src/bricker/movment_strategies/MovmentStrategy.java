package bricker.movment_strategies;

import danogl.GameObject;
import danogl.util.Vector2;

/**
 * An interface for defining different movement strategies
 * for game objects. Implementing classes must provide logic
 * to determine the movement direction based on game state or input.
 *
 * This promotes separation of concerns between the movement logic
 * and the game object's core behavior.
 *
 * @author salma
 */
public interface MovmentStrategy {

    /**
     * Calculates the movement direction for the specified game object
     * according to the logic defined in the implementing class.
     *
     * @param owner The game object for which to calculate movement.
     * @return A Vector2 representing the desired movement direction.
     */
    Vector2 calcMovementDir(GameObject owner);
}
