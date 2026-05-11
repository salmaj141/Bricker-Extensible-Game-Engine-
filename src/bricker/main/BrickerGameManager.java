package bricker.main;

import bricker.brick_strategies.BasicCollisionStrategy;
import bricker.brick_strategies.CollisionStrategy;
import bricker.brick_strategies.ExtraPaddleStrategy;
import bricker.brick_strategies.StrategyFactory;
import bricker.gameobjects.*;
import bricker.movment_strategies.UserMovmentStrategy;
import danogl.GameManager;
import danogl.GameObject;
import danogl.collisions.GameObjectCollection;
import danogl.collisions.Layer;
import danogl.gui.*;
import danogl.gui.rendering.ImageRenderable;
import danogl.gui.rendering.Renderable;
import danogl.util.Counter;
import danogl.util.Vector2;

import java.util.Random;

/**
 * BrickerGameManager is the central class that manages the entire Bricker game.
 * It is responsible for initializing the game state, rendering UI, handling user input,
 * creating game objects, and processing game logic such as ball movement,
 * paddle interactions, brick collisions, win/loss conditions, and lives.
 *
 * This class extends GameManager and uses a modular design to delegate
 * behavior via strategies and helper classes.
 *
 * @author mariam
 */
public class BrickerGameManager extends GameManager {

    /** Speed of the ball in both X and Y directions */
    public static final float BALL_SPEED = 200;

    /** Height of each brick in pixels */
    private static final int BRICK_SIZE = 15;

    /** Default number of bricks per row */
    private static final int DEFAULT_BRICKS_PER_ROW = 8;

    /** Default number of rows of bricks */
    private static final int DEFAULT_NUM_ROWS = 7;

    /** Number of lives the player starts with */
    private static final int INITIALIZE_LIVES = 3;

    /** Maximum number of lives a player can have */
    public static final int ABSOLUTE_MAX_LIVES = 4;

    /** Default size of the paddle */
    public static final Vector2 PADDLE_SIZE = new Vector2(250, 20);
    private final Counter lifeCounter = new Counter(3);
    private final int bricksPerRow;
    private final int numRows;
    private Ball ball;
    private Vector2 windowDimensions;
    private ImageReader imageReader;
    private WindowController windowController;//UserPaddle
    private HeartDisplay heartDisplay;
    private HeartDisplayText heartDisplayText;
    private Renderable puckImage;
    private GameObject userPaddle;
    private CollisionStrategy basicStrategy;
    private StrategyFactory strategyFactory;
    private GameObject extraPaddle = null;
    private ExtraPaddleStrategy extraPaddleStrategy = null;

    /**
     * Default constructor initializes game with default rows and bricks.
     */
    public BrickerGameManager() {
        this.bricksPerRow = DEFAULT_BRICKS_PER_ROW;
        this.numRows = DEFAULT_NUM_ROWS;
    }

    /**
     * Custom constructor for parameterized brick and row count.
     *
     * @param bricksPerRow number of bricks per row
     * @param numRows      number of rows of bricks
     */
    public BrickerGameManager(int bricksPerRow, int numRows) {
        this.bricksPerRow = bricksPerRow;
        this.numRows = numRows;
    }


    @Override
    public void initializeGame(ImageReader imageReader,
                               SoundReader soundReader,
                               UserInputListener inputListener,
                               WindowController windowController) {
        this.imageReader = imageReader;
        this.windowController = windowController;
        windowDimensions =getWindowDimensions();
        super.initializeGame(imageReader, soundReader, inputListener, windowController);
      setExtraPaddleStrategy(
        new ExtraPaddleStrategy(
        new BasicCollisionStrategy(this, ball), // or wrap something else
        getWindowDimensions(),
        imageReader,
                inputListener,
                PADDLE_SIZE,
        this
            )
        );


        //create wallpapaer
        Renderable wallpaperPic =
                imageReader.readImage("assets/DARK_BG2_small.jpeg",true);

        GameObject wallpaper = new GameObject(Vector2.ZERO,windowController.getWindowDimensions(),
                                                wallpaperPic);
        gameObjects().addGameObject(wallpaper, Layer.BACKGROUND);


        //creating ball
        Renderable ballImage =
        imageReader.readImage("assets/ball.png",true);
        Sound collisionSound = soundReader.readSound("assets/blop.wav");
        float ballVelY = BALL_SPEED ;
        float ballVelX = BALL_SPEED;
        Random ran = new Random();
        if(ran.nextBoolean()){
            ballVelX *= -1; //left in the x coordinate
        }
        if(ran.nextBoolean()){
            ballVelY *= -1;// down in the y coordinate
        }
        Vector2 originalVelocity = new Vector2(ballVelX,ballVelY);
        ball = new Ball(Vector2.ZERO, new Vector2(50 , 50),ballImage,collisionSound,originalVelocity);
        ball.setVelocity(originalVelocity);
        ball.setCenter(windowDimensions.mult(0.5f));
        gameObjects().addGameObject(ball);
        Renderable paddleImage = imageReader.readImage("assets/paddle.png",true);


        //create user paddle
        userPaddle = new Paddle(
                Vector2.ZERO,
                PADDLE_SIZE,
                paddleImage,
                new UserMovmentStrategy(inputListener,windowDimensions));
        userPaddle.setCenter(new Vector2(windowDimensions.x()/2, (int)windowDimensions.y()-30));
        userPaddle.setTag("paddle");
        gameObjects().addGameObject(userPaddle);



        //create walls
        createWalls(windowDimensions,10);


        //Generate bricks strategies
        this.strategyFactory = new StrategyFactory(
                imageReader,
                ball,
                getWindowDimensions(),
                this,
                inputListener
        );
        //create bricks
        Renderable brickImage =
                imageReader.readImage("assets/brick.png",true);
        createBricks(windowDimensions,brickImage);


        //HEARTS
        ImageRenderable heartImage = imageReader.readImage("assets/heart.png", true);
        Vector2 textPosition = new Vector2(10, windowDimensions.y() - 40);
        heartDisplayText = new HeartDisplayText(gameObjects(), textPosition,INITIALIZE_LIVES);
        heartDisplayText.setMaxHearts(ABSOLUTE_MAX_LIVES);

        Vector2 heartsStartPosition = textPosition.add(Vector2.of(30 + 5, 0)); // אחרי הטקסט
        heartDisplay = new HeartDisplay(gameObjects(), heartsStartPosition,
                 heartImage, INITIALIZE_LIVES,ABSOLUTE_MAX_LIVES);
        heartDisplay.setMaxHearts(ABSOLUTE_MAX_LIVES);
        gameObjects().addGameObject(heartDisplay, Layer.UI);


        //Puck Image
        puckImage = imageReader.readImage("assets/mockBall.png",true);

    }

    private void createWalls( Vector2 windowDimensions, float wallThickness) {
        GameObject topWall = new GameObject(
                Vector2.ZERO,
                new Vector2(windowDimensions.x(), wallThickness),
                null
        );
        GameObject leftWall = new GameObject(
                Vector2.ZERO,
                new Vector2(wallThickness, windowDimensions.y()),
                null
        );
        GameObject rightWall = new GameObject(
                new Vector2(windowDimensions.x() - wallThickness, 0),
                new Vector2(wallThickness, windowDimensions.y()),
                null
        );

        topWall.setTag("topWall");
        leftWall.setTag("wall");
        rightWall.setTag("wall");

        gameObjects().addGameObject(topWall);
        gameObjects().addGameObject(leftWall);
        gameObjects().addGameObject(rightWall);
    }




    private void createBricks(Vector2 windowDimensions, Renderable brickImage) {

        float gap = 5; // gap between bricks
        float sideMargin = 20; // safe margin from left and right edges

        float availableWidth = windowDimensions.x() - 2 * sideMargin - (bricksPerRow - 1) * gap;
        float brickWidth = availableWidth / bricksPerRow;
        for (int row = 0; row < numRows; row++) {
            for (int col = 0; col < bricksPerRow; col++) {
                Vector2 brickPos = new Vector2(
                        sideMargin + col * (brickWidth + gap),
                        100 + row * (BRICK_SIZE + gap) // start 100px from top
                );
                //Choosing randomly strategy for thr bricked
                CollisionStrategy strategy = generateRandomStrategy();
                GameObject brick = new Brick(
                        brickPos,
                        new Vector2(brickWidth, BRICK_SIZE),
                        brickImage,
                        strategy
                );
                gameObjects().addGameObject(brick);
            }
        }
    }


    private CollisionStrategy generateRandomStrategy() {

        return strategyFactory.generateRandomStrategy(0);
    }


    @Override
    public void update(float deltaTime) {
        super.update(deltaTime);
        checkforGameEnd();
    }


    /**
     * Checks whether an extra paddle currently exists in the game.
     *
     * @return true if an extra paddle is active; false otherwise.
     */
    public boolean hasExtraPaddle() {
        return extraPaddle != null;
    }

    /**
     * Sets the reference to the current extra paddle in the game.
     * Can also be used to clear it by passing null when the paddle is removed.
     *
     * @param paddle the extra paddle GameObject to set, or null to clear.
     */
    public void setExtraPaddle(GameObject paddle) {
        this.extraPaddle = paddle;
    }


    private void checkforGameEnd() {
        double ballHeight = ball.getCenter().y();

        String prompt = "";
        if(ballHeight >=windowDimensions.y()){ // if the ball fall in the ground

            // you lose
            if(checkIfNextLossEndsGame()){

                loseLife();
                prompt = "You lose!";
            }
            else {
                loseLife();
                ball.setCenter(new Vector2(windowDimensions.x()/2,windowDimensions.y()/2));
                ball.resetTurbo();
                float ballVelY = BALL_SPEED ;
                float ballVelX = BALL_SPEED;
                Random ran = new Random();
                if(ran.nextBoolean()){
                    ballVelX *= -1;
                }
                if(ran.nextBoolean()){
                    ballVelY *= -1;
                }
                ball.setVelocity(new Vector2(ballVelX,ballVelY));
            }
        }

        if(allBricksCleared()){  // 0 is the left-top corner
            //we win
            prompt = "You Win!";
        }
        if(!prompt.isEmpty()){
            prompt += " Play Again?";
            if(windowController.openYesNoDialog(prompt)){
                windowController.resetGame(); //If User choose YES
            }
            else{
                windowController.closeWindow(); //If User choose No
            }

        }
    }



    private boolean checkIfNextLossEndsGame() {
        return lifeCounter.value() <= 1;
    }

    /**
     * Returns the renderable image used for puck objects,
     * which visually resemble the main ball.
     *
     * @return the puck image Renderable.
     */
    public Renderable getMockBallImage() {
        return puckImage;
    }

    /**
     * Retrieves the current dimensions of the game window.
     *
     * @return a Vector2 representing the width and height of the window.
     */
    public Vector2 getWindowDimensions() {
        return windowController.getWindowDimensions();
    }

    //check if all the bricks are cleared from the game

    private boolean allBricksCleared() {
        for (GameObject obj : gameObjects()) {
            if (obj instanceof Brick) {
                return false;
            }
        }
        return true;
    }

    /**
     * Attempts to add a life. Only adds if not already at max.
     *
     * @return true if life was added, false otherwise
     */
    public boolean tryAddLife() {
        if (lifeCounter.value() < ABSOLUTE_MAX_LIVES) {
            lifeCounter.increment();
            heartDisplay.updateHearts(lifeCounter.value());
            heartDisplayText.updateLives(lifeCounter.value());
            return true;
        }
        return false;
    }

    /**
     * Decrements the life counter and updates heart displays.
     */
    public void loseLife() {
        lifeCounter.decrement();
        int remainingLives = lifeCounter.value();
        heartDisplay.updateHearts(remainingLives);
        heartDisplayText.updateLives(remainingLives);
    }

    /**
     * Returns the collection of all game objects currently in the game.
     *
     * @return the GameObjectCollection managing the game's objects.
     */
    public GameObjectCollection getGameObjects() {
        return gameObjects();
    }

    /**
     * Returns the main user-controlled paddle.
     *
     * @return the GameObject representing the main paddle.
     */
    public GameObject getMainPaddle() {
        return userPaddle;
    }


    /**
     * Sets the active ExtraPaddleStrategy used to manage the extra paddle behavior.
     *
     * @param extraPaddleStrategy the strategy instance to assign.
     */
    public void setExtraPaddleStrategy(ExtraPaddleStrategy extraPaddleStrategy) {
        this.extraPaddleStrategy = extraPaddleStrategy;
    }


    /**
     * The main entry point for the Bricker game.
     * <p>
     * If two command-line arguments are provided, they are parsed as the number
     * of bricks per row and the number of rows respectively. Otherwise, the game
     * launches with default configuration values.
     *
     * @param args optional command-line arguments: [bricksPerRow, numRows]
     */
    public static void main(String[] args) {


        if (args.length == 2) {
            int bricksPerRow = Integer.parseInt(args[0]);
            int numRows = Integer.parseInt(args[1]);
            new BrickerGameManager(bricksPerRow, numRows).run();
        } else {
            new BrickerGameManager().run();
        }
    }
}
