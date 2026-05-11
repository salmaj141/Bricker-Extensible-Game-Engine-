package bricker.brick_strategies;

import bricker.main.BrickerGameManager;
import bricker.gameobjects.Ball;
import danogl.GameObject;

/**
 * A basic strategy that removes the brick when hit,
 * and increments the collision counter of the main ball.
 *
 * @author salma
 */
public class BasicCollisionStrategy implements CollisionStrategy {

    private final BrickerGameManager gameManager;
    private final Ball ballReference;

    /**
     * Constructs a BasicCollisionStrategy.
     *
     * @param gameManager Reference to the game manager.
     * @param ballReference Reference to the main ball.
     */
    public  BasicCollisionStrategy(BrickerGameManager gameManager, Ball ballReference){
        this.gameManager = gameManager;
        this.ballReference = ballReference;
    }

    @Override
    public void onCollision(GameObject other, GameObject collision) {
        if(gameManager.getGameObjects().removeGameObject(other)){
            if(collision == ballReference){ //To counting just if the cooler is BasicBall
                ballReference.getCollisionCounterC().increment();//by reference
            }
        }
        gameManager.getGameObjects().removeGameObject(other);
    }
}
