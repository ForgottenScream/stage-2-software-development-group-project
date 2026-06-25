package src;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;

public class AddDoctor extends UI {
	private JTextField text_fname;
    private JTextField text_lname;
    private JTextField text_tel;
    private JTextField text_background;
	public final String username;

	public static void main(String[] args) {
        AddDoctor test = new AddDoctor("test");
		test.display();
    }
	public AddDoctor(String username) {
		super("Admin - Add a new Doctor");
		this.username = username;

		System.out.println("Logged in username: " + username);
		// JFrame fields
		JLabel label_fname = new JLabel("First Name:");
		frame.add(label_fname, constraint);

		constraint.gridx = 1;
		text_fname = new JTextField();
		text_fname.setColumns(20);
		frame.add(text_fname, constraint);

		constraint.gridx = 0;
		constraint.gridy = 1;
		JLabel label_lname = new JLabel("Last Name:");
		frame.add(label_lname, constraint);

		constraint.gridx = 1;
		text_lname = new JTextField();
		text_lname.setColumns(20);
		frame.add(text_lname, constraint);

		constraint.gridx = 0;
		constraint.gridy = 2;
		JLabel label_tel = new JLabel("Telephone Number:");
		frame.add(label_tel, constraint);

		constraint.gridx = 1;
		text_tel = new JTextField();
		text_tel.setColumns(20);
		frame.add(text_tel, constraint);

		constraint.gridx = 0;
		constraint.gridy = 3;
		JLabel label_background = new JLabel("Background:");
		frame.add(label_background, constraint);

		constraint.gridx = 1;
		text_background = new JTextField();
		text_background.setColumns(20);
		frame.add(text_background, constraint);

		constraint.gridx = 0;
		constraint.gridy = 4;
		JButton button_submit = new JButton("Add Doctor");
		frame.add(button_submit, constraint);

		button_submit.addActionListener(event -> {
			Doctor new_doctor = new Doctor(
					text_fname.getText(),
					text_lname.getText(),
					text_tel.getText(),
					text_background.getText()
			);
			db.addDoctor(new_doctor);
			showConfirmationDialog("Doctor added", "Doctor added successfully");
			logger.logUserAddDoctor(username,new_doctor);

		});

		// Back button
		constraint.gridx = 1;
		JButton button_back = new JButton("Back");
		frame.add(button_back, constraint);

		button_back.addActionListener(event -> {
			frame.dispose();
			AdminPortal adminPortal = new AdminPortal(username);
			adminPortal.display();
		});
	}
}