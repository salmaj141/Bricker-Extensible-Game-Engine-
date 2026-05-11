package bricker.brick_strategies;

import bricker.main.BrickerGameManager;
import bricker.gameobjects.Ball;
import danogl.gui.ImageReader;
import danogl.gui.UserInputListener;
import danogl.util.Vector2;

import java.util.Random;

/**
 * A factory class responsible for generating random collision strategies
 * for bricks in the Bricker game. The factory enforces constraints such
 * as strategy probability and a maximum depth of nested double strategies.
 * <p>
 * Strategy probabilities:
 * <ul>
 *   <li>50% Basic strategy</li>
 *   <li>10% AddPucksStrategy</li>
 *   <li>10% ExtraPaddleStrategy</li>
 *   <li>10% ActivateTurboStrategy</li>
 *   <li>10% HeartDropStrategy</li>
 *   <li>10% DoubleBehaviorStrategy (recursive up to depth limit)</li>
 * </ul>
 *
 * @author salma
 */
public class StrategyFactory {
    private static final int MAX_DEPTH = 2;
    private final Random rand = new Random();

    private final ImageReader imageReader;
    private final Ball ball;
    private final Vector2 windowDimensions;
    private final BrickerGameManager gameManager;
    private final UserInputListener inputListener;

    /**
     * Constructs a new strategy factory.
     *
     * @param imageReader       Reader for loading images.
     * @param ball     A reference to the main ball.
     * @param windowDimensions  Dimensions of the game window.
     * @param gameManager       The game manager.
     * @param inputListener     Used for paddle strategies.
     */
    public StrategyFactory(
                           ImageReader imageReader,
                           Ball ball,
                           Vector2 windowDimensions,
                           BrickerGameManager gameManager,
                           UserInputListener inputListener) {
        this.imageReader = imageReader;
        this.ball = ball;
        this.windowDimensions = windowDimensions;
        this.gameManager = gameManager;
        this.inputListener = inputListener;
    }

    /**
     * Generates a random collision strategy based on defined probabilities.
     * Recursively generates double strategies, respecting a maximum nesting depth.
     *
     * @param depth The current depth of recursive strategy generation.
     * @return A randomly selected CollisionStrategy.
     */
    public CollisionStrategy generateRandomStrategy(int depth) {
        int choice = rand.nextInt(10); // 0-9

        if (choice < 5) {
            // 0-4 → 50% chance for basic strategy
            return new BasicCollisionStrategy(gameManager, ball);
        }
        // 5-9 → special behaviors (each with 1/10 probability)
        return createStrategyByIndex(choice - 5, depth); // map 5-9 to 0-4
    }

    /**
     * Returns a specific special strategy based on an index value.
     * Enforces maximum depth when generating double strategies.
     *
     * @param index The strategy index (0–4).
     * @param depth The current recursive depth.
     * @return The generated CollisionStrategy.
     */
    private CollisionStrategy createStrategyByIndex(int index, int depth) {
        CollisionStrategy baseStrategy = new BasicCollisionStrategy(gameManager, ball);

        switch (index) {
            case 0:
                return new AddPucksStrategy(gameManager, ball);
            case 1:
                return new ExtraPaddleStrategy(baseStrategy, windowDimensions
                        , imageReader, inputListener,
                        gameManager.getMainPaddle().getDimensions(),
                        gameManager);
            case 2:
                return new ActivateTurboStrategy( gameManager, ball, imageReader);
            case 3:
                return new HeartDropStrategy( imageReader, gameManager,gameManager.getWindowDimensions());
            case 4:
                if (depth >= MAX_DEPTH) {
                    return baseStrategy;
                }
                CollisionStrategy first = generateRandomStrategy(depth + 1);
                CollisionStrategy second = generateRandomStrategy(depth + 1);
                return new DoubleBehaviorStrategy( first, second,gameManager);
            default:
                return baseStrategy; // fallback safety
        }

    }
}
