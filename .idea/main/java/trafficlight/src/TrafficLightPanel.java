import javax.swing.*;
import java.awt.*;

/**
 * Custom JPanel that handles all drawing operations for the traffic light.
 * Demonstrates output primitives: rectangles, circles, and polygons.
 */
public class TrafficLightPanel extends JPanel {
    private LightState currentState;
    private int timeRemaining;
    private boolean isNightMode;
    private boolean pedestrianWaiting;

    // Color constants
    private static final Color POLE_COLOR = new Color(80, 80, 80);
    private static final Color BOX_COLOR = new Color(40, 40, 40);
    private static final Color OFF_LIGHT_COLOR = new Color(60, 20, 20);
    private static final Color OFF_YELLOW_COLOR = new Color(60, 60, 20);
    private static final Color OFF_GREEN_COLOR = new Color(20, 60, 20);
    private static final Color ROAD_COLOR = new Color(60, 60, 60);
    private static final Color SKY_DAY = new Color(135, 206, 235);
    private static final Color SKY_NIGHT = new Color(20, 24, 60);
    private static final Color GROUND_COLOR = new Color(100, 160, 100);

    public TrafficLightPanel() {
        this.currentState = LightState.RED;
        this.timeRemaining = currentState.getDurationSeconds();
        this.isNightMode = false;
        this.pedestrianWaiting = false;
        setPreferredSize(new Dimension(600, 500));
        setBackground(SKY_DAY);
    }

    public void setState(LightState state, int timeRemaining) {
        this.currentState = state;
        this.timeRemaining = timeRemaining;
        repaint();
    }

    public void setNightMode(boolean nightMode) {
        this.isNightMode = nightMode;
        setBackground(nightMode ? SKY_NIGHT : SKY_DAY);
        repaint();
    }

    public void setPedestrianWaiting(boolean waiting) {
        this.pedestrianWaiting = waiting;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Enable anti-aliasing for smoother edges
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        // Calculate scaling based on panel size (window-to-viewport transformation)
        double scaleX = getWidth() / 600.0;
        double scaleY = getHeight() / 500.0;

        drawRoad(g2d, scaleX, scaleY);
        drawPole(g2d, scaleX, scaleY);
        drawTrafficLightBox(g2d, scaleX, scaleY);
        drawLights(g2d, scaleX, scaleY);
        drawTimerDisplay(g2d, scaleX, scaleY);
        drawRoadMarkings(g2d, scaleX, scaleY);
    }

    /**
     * Draw the road surface and ground.
     * Uses filled rectangles (output primitive).
     */
    private void drawRoad(Graphics2D g, double sx, double sy) {
        // Ground
        g.setColor(GROUND_COLOR);
        g.fillRect(0, (int)(350 * sy), getWidth(), (int)(150 * sy));

        // Road
        g.setColor(ROAD_COLOR);
        g.fillRect(0, (int)(380 * sy), getWidth(), (int)(100 * sy));

        // Sidewalk
        g.setColor(new Color(180, 180, 180));
        g.fillRect(0, (int)(370 * sy), getWidth(), (int)(15 * sy));
    }

    /**
     * Draw the traffic light pole.
     * Uses filled rectangles.
     */
    private void drawPole(Graphics2D g, double sx, double sy) {
        int poleX = (int)(285 * sx);
        int poleY = (int)(200 * sy);
        int poleWidth = (int)(30 * sx);
        int poleHeight = (int)(180 * sy);

        g.setColor(POLE_COLOR);
        g.fillRect(poleX, poleY, poleWidth, poleHeight);

        // Pole highlight for 3D effect
        g.setColor(new Color(100, 100, 100));
        g.fillRect(poleX, poleY, (int)(10 * sx), poleHeight);
    }

    /**
     * Draw the main traffic light housing box.
     * Uses rounded rectangle (output primitive variation).
     */
    private void drawTrafficLightBox(Graphics2D g, double sx, double sy) {
        int boxX = (int)(230 * sx);
        int boxY = (int)(50 * sy);
        int boxWidth = (int)(140 * sx);
        int boxHeight = (int)(260 * sy);

        // Main box
        g.setColor(BOX_COLOR);
        g.fillRoundRect(boxX, boxY, boxWidth, boxHeight, 20, 20);

        // Box border
        g.setColor(Color.BLACK);
        g.setStroke(new BasicStroke(3));
        g.drawRoundRect(boxX, boxY, boxWidth, boxHeight, 20, 20);

        // Visor/shade on top
        g.setColor(new Color(30, 30, 30));
        int[] xPoints = {(int)(220 * sx), (int)(380 * sx), (int)(390 * sx), (int)(210 * sx)};
        int[] yPoints = {(int)(50 * sy), (int)(50 * sy), (int)(40 * sy), (int)(40 * sy)};
        g.fillPolygon(xPoints, yPoints, 4);
    }

    /**
     * Draw the three lights (red, yellow, green).
     * Active light is bright; inactive lights are dimmed.
     * Uses filled circles (output primitive).
     */
    private void drawLights(Graphics2D g, double sx, double sy) {
        int centerX = (int)(300 * sx);
        int[] lightY = {(int)(100 * sy), (int)(175 * sy), (int)(250 * sy)};
        int lightRadius = (int)(40 * Math.min(sx, sy));

        LightState[] states = {LightState.RED, LightState.YELLOW, LightState.GREEN};
        Color[] offColors = {OFF_LIGHT_COLOR, OFF_YELLOW_COLOR, OFF_GREEN_COLOR};

        for (int i = 0; i < 3; i++) {
            // Draw glow effect if active
            if (currentState == states[i]) {
                g.setColor(new Color(states[i].getColor().getRed(),
                        states[i].getColor().getGreen(),
                        states[i].getColor().getBlue(), 80));
                g.fillOval(centerX - lightRadius - 10, lightY[i] - lightRadius - 10,
                        (lightRadius + 10) * 2, (lightRadius + 10) * 2);
            }

            // Draw the light circle
            g.setColor(currentState == states[i] ? states[i].getColor() : offColors[i]);
            g.fillOval(centerX - lightRadius, lightY[i] - lightRadius,
                    lightRadius * 2, lightRadius * 2);

            // Light border
            g.setColor(Color.BLACK);
            g.setStroke(new BasicStroke(2));
            g.drawOval(centerX - lightRadius, lightY[i] - lightRadius,
                    lightRadius * 2, lightRadius * 2);

            // Light highlight (reflection)
            if (currentState == states[i]) {
                g.setColor(new Color(255, 255, 255, 80));
                g.fillOval(centerX - lightRadius + 8, lightY[i] - lightRadius + 5,
                        lightRadius, lightRadius / 2);
            }
        }
    }

    /**
     * Draw the countdown timer display.
     */
    private void drawTimerDisplay(Graphics2D g, double sx, double sy) {
        int displayX = (int)(260 * sx);
        int displayY = (int)(320 * sy);

        // Timer background
        g.setColor(new Color(20, 20, 20));
        g.fillRoundRect(displayX, displayY, (int)(80 * sx), (int)(40 * sy), 10, 10);
        g.setColor(Color.WHITE);
        g.drawRoundRect(displayX, displayY, (int)(80 * sx), (int)(40 * sy), 10, 10);

        // Timer text
        g.setFont(new Font("Consolas", Font.BOLD, (int)(24 * Math.min(sx, sy))));
        String timeText = String.format("%02d", timeRemaining);
        FontMetrics fm = g.getFontMetrics();
        int textX = displayX + ((int)(80 * sx) - fm.stringWidth(timeText)) / 2;
        int textY = displayY + (int)(28 * sy);
        g.setColor(currentState.getColor());
        g.drawString(timeText, textX, textY);
    }

    /**
     * Draw road markings (dashed center line).
     */
    private void drawRoadMarkings(Graphics2D g, double sx, double sy) {
        g.setColor(Color.YELLOW);
        int dashLength = (int)(30 * sx);
        int dashGap = (int)(20 * sx);
        int y = (int)(430 * sy);
        int dashHeight = (int)(4 * sy);

        for (int x = 0; x < getWidth(); x += dashLength + dashGap) {
            g.fillRect(x, y, dashLength, dashHeight);
        }

        // Stop line
        g.setColor(Color.WHITE);
        g.fillRect((int)(200 * sx), (int)(390 * sy), (int)(200 * sx), (int)(6 * sy));
    }
}