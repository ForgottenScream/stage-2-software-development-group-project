package src;

import javax.swing.*;
import java.awt.*;

public class UI {
    protected final Database db;
    protected final JFrame frame;
    protected final GridBagConstraints constraint;
    // fixed size for all windows, it is an interface for a GP so consistency is a must.
    private static final int FRAME_WIDTH = 1200;
    private static final int FRAME_HEIGHT = 800;
    public UserLogger logger;

    public UI(String title) {
        this.db = new Database();
        this.constraint = new GridBagConstraints();
        this.logger = new UserLogger();

        frame = new JFrame(title);
        frame.setSize(FRAME_WIDTH, FRAME_HEIGHT); // Sets the width and height for frame
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // closes program on X
        frame.setLocationRelativeTo(null); // Centers window
		frame.setLayout(new GridBagLayout());
		constraint.gridx = 0;
		constraint.gridy = 0;
    }

    public void display() {
        frame.setVisible(true);
    }

    protected void showConfirmationDialog(String title, String message) {
        JOptionPane.showMessageDialog(frame, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    protected void showErrorDialog(String title, String message) {
        JOptionPane.showMessageDialog(frame, message, title, JOptionPane.ERROR_MESSAGE);
    }
}
