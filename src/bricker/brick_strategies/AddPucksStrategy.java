package bricker.brick_strategies;

import bricker.main.BrickerGameManager;
import bricker.gameobjects.Ball;
import bricker.gameobjects.Puck;
import danogl.GameObject;
import danogl.gui.Sound;
import danogl.gui.rendering.Renderable;
import danogl.util.Vector2;

import java.util.Random;

/**
 * A collision strategy that adds two Puck balls when a brick is broken.
 * The new balls move in random directions and behave independently.
 *
 * @author mariam
 */
public class AddPucksStrategy implements CollisionStrategy {

    private final BrickerGameManager gameManager;
    private final Ball ballReference;
    private final Sound collisionSound;

    /**
     * Constructs a new AddPucksStrategy.
     *
     * @param gameManager The game manager instance.
     * @param ballReference Reference to the main ball for sound and dimension data.
     */
    public AddPucksStrategy( BrickerGameManager gameManager, Ball ballReference) {
        this.gameManager = gameManager;
        this.ballReference = ballReference;
        this.collisionSound = ballReference.getCollisionSound();
    }

    @Override
    public void onCollision(GameObject brick, GameObject collision) {

        collisionSound.play();
        if(gameManager.getGameObjects().removeGameObject(brick)){
            if(collision == ballReference){
                ballReference.getCollisionCounterC().increment(); //by reference
            }
        }
        Vector2 puckSize = ballReference.getDimensions().mult(Puck.PUCK_SIZE_RATIO);
        Vector2 center = brick.getCenter();
        Renderable puckImage = gameManager.getMockBallImage(); // צריך לאחסן רפרנס לתמונה
        for (int i = 0; i < 2; i++) {

            Puck puck = new Puck(center,puckSize, puckImage,
                     gameManager, ballReference.getCollisionSound());
            puck.setVelocity(randomPuckVelocity());
            gameManager.getGameObjects().addGameObject(puck);
        }
    }

    /**
     * Generates a random velocity in the upper half-plane.
     *
     * @return A velocity vector for the new puck.
     */
    private Vector2 randomPuckVelocity() {

        float puckVelocity = BrickerGameManager.BALL_SPEED;
        Random random = new Random();
        double angle = random.nextDouble() * Math.PI; // upper half (0 to π)

        float dx = (float) Math.cos(angle);
        float dy = (float) Math.sin(angle);

        Vector2 unitDir = new Vector2(dx, dy).normalized();
        return unitDir.mult(puckVelocity);
    }

}
