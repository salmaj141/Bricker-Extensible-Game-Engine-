package bricker.gameobjects;

import danogl.GameObject;
import danogl.collisions.Collision;
import danogl.gui.Sound;
import danogl.gui.rendering.Renderable;
import danogl.util.Counter;
import danogl.util.Vector2;

/**
 * The Ball class represents the main ball in the game. It can bounce off walls and paddles,
 * keep track of collision count, and enter/exit turbo mode which increases its speed temporarily.
 *
 * @author mariam
 */
public class Ball extends GameObject {

    private static final float TURBO_FACTOR = 2f;
    private static final int TURBO_ACTIVE_NUM_COLLISIONS = 6;
    private final Sound collisionSound;
    private final Counter collisionCounter ;
    private final Vector2 baseVelocity;
    private Renderable originalRenderable;
    private int turboActivationCollisionCount = -1;


    /**
     * Constructs a new Ball instance.
     *
     * @param topLeftCorner        Position of the ball.
     * @param dimensions           Size of the ball.
     * @param originalRenderable   The initial renderable of the ball.
     * @param collisionSound       The sound played upon collision.
     * @param originalVelocity     The original velocity of the ball.
     */
    public Ball(Vector2 topLeftCorner,
                Vector2 dimensions,
                Renderable originalRenderable,
                Sound collisionSound,
                Vector2 originalVelocity) {
        super(topLeftCorner, dimensions, originalRenderable);
        this.collisionSound = collisionSound;
        this.baseVelocity = originalVelocity;
        this.originalRenderable = originalRenderable;
        collisionCounter = new Counter(0);
        this.setTag("ball");

    }



    @Override
    public void onCollisionEnter(GameObject other, Collision collision) {
        super.onCollisionEnter(other, collision);

        Vector2 newVel = getVelocity().flipped(collision.getNormal());
        setVelocity(newVel);
        collisionSound.play();
        collisionCounter.increment();

        if (isTurboActive() &&
                (collisionCounter.value() - turboActivationCollisionCount >=
                        TURBO_ACTIVE_NUM_COLLISIONS)) {

            // חזרה למצב רגיל
            renderer().setRenderable(originalRenderable);
            turboActivationCollisionCount = -1;

            // קבע מהירות רגילה בכיוון מותאם להתנגשות
            Vector2 correctedVelocity = baseVelocity.flipped(collision.getNormal());

            if ("paddle".equals(other.getTag()) && correctedVelocity.y() > 0) {
                correctedVelocity = new Vector2(correctedVelocity.x(), -Math.abs(correctedVelocity.y()));
            }

            // תיקון מהירות אם זה wall
            if ("wall".equals(other.getTag())) {
                float fixedX = correctedVelocity.x();
                float fixedY = correctedVelocity.y();

                // ← בדוק אם הקיר הוא ימין או שמאל (ציר X)
                if (collision.getNormal().x() == -1) {
                    // התנגשות בקיר ימני → צריך לשלוח שמאלה (מהירות X שלילית)
                    fixedX = -Math.abs(fixedX);
                } else if (collision.getNormal().x() == 1) {
                    // התנגשות בקיר שמאלי → צריך לשלוח ימינה (מהירות X חיובית)
                    fixedX = Math.abs(fixedX);
                }

                // ← בדוק אם הקיר הוא עליון (ציר Y)
                if (collision.getNormal().y() == 1) {
                    // פגיעה בתקרה → מהירות Y שלילית (כלפי מעלה)
                    fixedY = -Math.abs(fixedY);
                }

                correctedVelocity = new Vector2(fixedX, fixedY);
            }

            setVelocity(correctedVelocity);
        }
    }


    /**
     * Activates turbo mode on the ball, increasing speed and changing appearance.
     * @param turboRenderable The renderable used for turbo mode.
     */
    public void activeTurbo(Renderable turboRenderable){
        if (isTurboActive()) {
            return;
            //Don't do anything - it already in TURBO case
        }

        turboActivationCollisionCount = collisionCounter.value();
        originalRenderable = renderer().getRenderable();

        setVelocity(baseVelocity.mult(TURBO_FACTOR));
        renderer().setRenderable(turboRenderable);
    }

    /**
     * Resets the ball from turbo mode to normal mode.
     */
    public void resetTurbo() {
        if (isTurboActive()) {
            setVelocity(baseVelocity);
            renderer().setRenderable(originalRenderable);
            turboActivationCollisionCount = -1;
        }
    }


    /**
     * @return true if turbo mode is active.
     */
    public boolean isTurboActive(){
        return turboActivationCollisionCount != -1;
    }

    /**
     * @return Counter that tracks number of collisions.
     */
    public Counter getCollisionCounterC() {
        return collisionCounter;
    }

    /**
     * @return int that represent the number of ball collisions.
     */
    public int getCollisionCounter() {
        return collisionCounter.value();
    }

    /**
     * @return The sound played on collision.
     */
    public Sound getCollisionSound(){
        return collisionSound;
    }


}
