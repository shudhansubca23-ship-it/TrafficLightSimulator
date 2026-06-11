import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Main application class for the Traffic Light Simulator.
 * Manages the timer, state transitions, and user interface controls.
 */
public class TrafficLightSimulator extends JFrame {
    private TrafficLightPanel lightPanel;
    private LightState currentState;
    private int timeRemaining;
    private Timer timer;
    private JLabel stateLabel;
    private JLabel timeLabel;
    private JToggleButton nightModeButton;
    private JButton pedestrianButton;
    private JButton emergencyButton;
    private boolean emergencyMode;

    public TrafficLightSimulator() {
        setTitle("Traffic Light Simulator - Computer Graphics Mini-Project");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        currentState = LightState.RED;
        timeRemaining = currentState.getDurationSeconds();
        emergencyMode = false;

        initializeComponents();
        setupTimer();
        pack();
        setLocationRelativeTo(null);
        setResizable(true);
    }

    private void initializeComponents() {
        // Drawing panel
        lightPanel = new TrafficLightPanel();
        add(lightPanel, BorderLayout.CENTER);

        // Control panel
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new GridBagLayout());
        controlPanel.setBackground(new Color(240, 240, 240));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // State indicator
        gbc.gridx = 0;
        gbc.gridy = 0;
        stateLabel = new JLabel("Current: RED");
        stateLabel.setFont(new Font("Arial", Font.BOLD, 16));
        controlPanel.add(stateLabel, gbc);

        // Time display
        gbc.gridx = 1;
        timeLabel = new JLabel("Time: 10s");
        timeLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        controlPanel.add(timeLabel, gbc);

        // Night mode toggle
        gbc.gridx = 0;
        gbc.gridy = 1;
        nightModeButton = new JToggleButton("Night Mode");
        nightModeButton.addActionListener(e ->
                lightPanel.setNightMode(nightModeButton.isSelected()));
        controlPanel.add(nightModeButton, gbc);

        // Pedestrian button
        gbc.gridx = 1;
        pedestrianButton = new JButton("Pedestrian Crossing");
        pedestrianButton.addActionListener(e -> handlePedestrianRequest());
        controlPanel.add(pedestrianButton, gbc);

        // Emergency button
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        emergencyButton = new JButton("EMERGENCY MODE (All Stop)");
        emergencyButton.setBackground(Color.RED);
        emergencyButton.setForeground(Color.WHITE);
        emergencyButton.addActionListener(e -> handleEmergency());
        controlPanel.add(emergencyButton, gbc);

        add(controlPanel, BorderLayout.SOUTH);
    }

    private void setupTimer() {
        // Timer fires every second
        timer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateTimer();
            }
        });
        timer.start();
    }

    private void updateTimer() {
        if (emergencyMode) {
            return; // Don't cycle when in emergency mode
        }

        timeRemaining--;

        if (timeRemaining <= 0) {
            // Transition to next state
            currentState = currentState.next();
            timeRemaining = currentState.getDurationSeconds();
        }

        updateDisplay();
    }

    private void updateDisplay() {
        lightPanel.setState(currentState, timeRemaining);
        stateLabel.setText("Current: " + currentState.name());
        timeLabel.setText("Time: " + timeRemaining + "s");
    }

    private void handlePedestrianRequest() {
        // Speed up transition to RED for pedestrian crossing
        if (currentState == LightState.GREEN && timeRemaining > 3) {
            timeRemaining = 3; // Speed up to yellow then red
        }
        lightPanel.setPedestrianWaiting(true);
    }

    private void handleEmergency() {
        emergencyMode = !emergencyMode;
        if (emergencyMode) {
            // Force all lights to flash red
            timer.stop();
            currentState = LightState.RED;
            timeRemaining = 0;
            emergencyButton.setText("RESUME NORMAL OPERATION");
            emergencyButton.setBackground(Color.ORANGE);
        } else {
            // Resume normal operation
            currentState = LightState.RED;
            timeRemaining = currentState.getDurationSeconds();
            emergencyButton.setText("EMERGENCY MODE (All Stop)");
            emergencyButton.setBackground(Color.RED);
            timer.start();
        }
        updateDisplay();
    }

    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            TrafficLightSimulator simulator = new TrafficLightSimulator();
            simulator.setVisible(true);
        });
    }
}