package bricker.brick_strategies;

import bricker.main.BrickerGameManager;
import bricker.gameobjects.Ball;
import danogl.GameObject;
import danogl.gui.ImageReader;
import danogl.gui.rendering.Renderable;

/**
 * A collision strategy that activates turbo mode on the main ball when it collides
 * with a brick. Turbo mode changes the ball's appearance and increases speed
 * for a limited number of hits.
 *
 * @author salma
 */
public class ActivateTurboStrategy implements CollisionStrategy {


    private final BrickerGameManager gameManager;
    private final Ball ballReference;
    private final ImageReader imageReader;

    /**
     * Constructs a new ActivateTurboStrategy.
     *
     * @param gameManager The game manager instance.
     * @param ballReference Reference to the main ball.
     * @param imageReader Image reader for loading the turbo image.
     */
    public ActivateTurboStrategy( BrickerGameManager gameManager,
                                 Ball ballReference, ImageReader imageReader) {
        this.gameManager = gameManager;
        this.ballReference = ballReference;
        this.imageReader = imageReader;
    }


    @Override
    public void onCollision(GameObject other, GameObject collision) {
        if(gameManager.getGameObjects().removeGameObject(other)){
            if(collision == ballReference){
                ballReference.getCollisionCounterC().increment(); //by reference

                Renderable turboImage = imageReader.readImage("assets/redball.png", true);
                ballReference.activeTurbo(turboImage);

            }
        }
    }
}
