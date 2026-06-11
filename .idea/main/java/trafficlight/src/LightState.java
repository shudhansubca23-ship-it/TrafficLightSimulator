import java.awt.Color;

/**
 * Enum representing the three states of a traffic light.
 * Each state has an associated color and duration in seconds.
 */
public enum LightState {
    RED(Color.RED, 10),           // Red light: 10 seconds
    YELLOW(Color.YELLOW, 3),     // Yellow light: 3 seconds
    GREEN(Color.GREEN, 8);       // Green light: 8 seconds

    private final Color color;
    private final int durationSeconds;

    LightState(Color color, int durationSeconds) {
        this.color = color;
        this.durationSeconds = durationSeconds;
    }

    public Color getColor() { return color; }
    public int getDurationSeconds() { return durationSeconds; }

    /**
     * Get the next state in the traffic light cycle.
     * RED -> GREEN -> YELLOW -> RED
     */
    public LightState next() {
        switch (this) {
            case RED:    return GREEN;
            case GREEN:  return YELLOW;
            case YELLOW: return RED;
            default:     return RED;
        }
    }
}