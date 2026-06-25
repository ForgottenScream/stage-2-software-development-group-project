package src;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JPasswordField;
import javax.swing.SwingConstants;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Login extends UI {
	private final JTextField text_user;
	private final JPasswordField text_pass;

	// JDialog fields
	private final JDialog dialog;

	public Login() {
		super("Admin - Login");

		dialog = new JDialog(frame, "Login failed");
		dialog.setSize(500, 100);
		dialog.setLocationRelativeTo(frame);
		JLabel label_error = new JLabel("The entered username or password is invalid.", SwingConstants.CENTER);
		dialog.add(label_error);

		// JFrame for login window
		// JFrame fields
		JLabel label_user = new JLabel("Username:");
		this.frame.add(label_user, constraint);
		
		constraint.gridx = 1;
		text_user = new JTextField();
		text_user.setColumns(20);
		frame.add(text_user, constraint);
		
		constraint.gridx = 0;
		constraint.gridy = 1;
		JLabel label_pass = new JLabel("Password:");
		frame.add(label_pass, constraint);
		
		constraint.gridx = 1;
		text_pass = new JPasswordField();
		text_pass.setColumns(20);
		frame.add(text_pass, constraint);
		
		constraint.gridx = 0;
		constraint.gridy = 2;
		JButton button_submit = new JButton("Login");
		frame.add(button_submit, constraint);
		
		button_submit.addActionListener(new LoginActionListener());
    }
	private class LoginActionListener implements ActionListener {
		@Override
		public void actionPerformed(ActionEvent event) {
			String username = text_user.getText();
			String password = new String(text_pass.getPassword());

			String storedPassword = db.getPasswordFromUser(username);
			if(password.isEmpty() || storedPassword.isEmpty()) {
				dialog.setVisible(true);
			}
			else if (storedPassword.equals(password) && db.checkIfAdmin(username)) {
				logger.logUserLogin(username);
				// Other fields
				AdminPortal nextUI = new AdminPortal(username);
				nextUI.display();
				frame.dispose();
			} else {
				dialog.setVisible(true);
				clearInputFields();
			}
		}
	}

	private void clearInputFields() { //on failed attempts
		text_user.setText("");
		text_pass.setText("");
	}
}