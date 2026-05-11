package bricker.movment_strategies;

import danogl.GameObject;
import danogl.gui.UserInputListener;
import danogl.util.Vector2;

import java.awt.event.KeyEvent;

/**
 * A movement strategy for game objects that move based on user keyboard input.
 * This strategy enables horizontal movement within the window bounds,
 * responding to left and right arrow key presses.
 *
 * @author salma
 */
public class UserMovmentStrategy implements MovmentStrategy {


    private final UserInputListener inputListener;
    private final Vector2 windowDimensions;


    /**
     * Constructs a user movement strategy.
     *
     * @param inputListener    An input listener for detecting key presses.
     * @param windowDimensions The dimensions of the game window, used to limit movement.
     */
    public UserMovmentStrategy(UserInputListener inputListener, Vector2 windowDimensions) {
        this.inputListener = inputListener;
        this.windowDimensions = windowDimensions;
    }


    /**
     * Calculates the direction in which the object should move
     * based on current user input. Only allows movement left or right,
     * and prevents moving beyond the window bounds.
     *
     * @param owner The game object using this movement strategy.
     * @return A vector representing the movement direction: left, right, or zero.
     */
    @Override
    public Vector2 calcMovementDir(GameObject owner) {
        Vector2 movmentDir= Vector2.ZERO;
        Vector2 leftCorner = owner.getTopLeftCorner();
        float paddleWidth = owner.getDimensions().x();
        float rightCorner = paddleWidth+leftCorner.x();

        if(inputListener.isKeyPressed(KeyEvent.VK_LEFT)) {
            if(leftCorner.x() > 0){
                movmentDir = movmentDir.add(Vector2.LEFT);
            }
        }
        if(inputListener.isKeyPressed(KeyEvent.VK_RIGHT)) {
            if(rightCorner < windowDimensions.x()){
                movmentDir = movmentDir.add(Vector2.RIGHT); // if press > move right
            }
        }
        return movmentDir;
    }
}
