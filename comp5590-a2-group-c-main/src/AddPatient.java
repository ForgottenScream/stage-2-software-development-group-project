package src;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JPanel;

import java.util.ArrayList;
import java.util.Arrays;

public class AddPatient extends UI {
	private final JTextField text_fname;
    private final JTextField text_lname;
    private final JTextField text_tel;
    private final JTextField text_dob;
    private final JTextField text_gender;
    private final JComboBox<String> drop_down;
	public final String username;

    public static void main(String[] args) {
        AddPatient test = new AddPatient("test");
		test.display();
    }

    public AddPatient(String username) {
        super("Admin - Add a new Patient");
	    // JFrame fields
	    JLabel label_fname = new JLabel("First Name:");
		frame.add(label_fname, constraint);
		this.username = username;
		
		constraint.gridx = 1;
		text_fname = new JTextField();
		text_fname.setColumns(10);
		frame.add(text_fname, constraint);
		
		constraint.gridx = 0;
		constraint.gridy = 1;
	    JLabel label_lname = new JLabel("Last Name:");
		frame.add(label_lname, constraint);
		
		constraint.gridx = 1;
		text_lname = new JTextField();
		text_lname.setColumns(10);
		frame.add(text_lname, constraint);

		constraint.gridx = 0;
		constraint.gridy = 2;
	    JLabel label_tel = new JLabel("Telephone Number:");
		frame.add(label_tel, constraint);
		
		constraint.gridx = 1;
		text_tel = new JTextField();
		text_tel.setColumns(10);
		frame.add(text_tel, constraint);

		constraint.gridx = 0;
		constraint.gridy = 3;
	    JLabel label_dob = new JLabel("Date of Birth:");
		frame.add(label_dob, constraint);
		
		constraint.gridx = 1;
		text_dob = new JTextField();
		text_dob.setColumns(10);
		frame.add(text_dob, constraint);

        constraint.gridx = 0;
		constraint.gridy = 4;
	    JLabel label_gender = new JLabel("Gender:");
		frame.add(label_gender, constraint);
		
		constraint.gridx = 1;
		text_gender = new JTextField();
		text_gender.setColumns(10);
		frame.add(text_gender, constraint);

        constraint.gridx = 0;
		constraint.gridy = 5;
	    JLabel label_doctor = new JLabel("Doctor:");
		frame.add(label_doctor, constraint);
		
		constraint.gridx = 1;
		ArrayList<Doctor> doctors = db.getAllDoctors();
		String[] doctor_names = new String[doctors.size()];
		for (int i = 0; i < doctors.size(); i++) {
			doctor_names[i] = String.format("%s %s", doctors.get(i).getFirstName(), doctors.get(i).getLastName());
		}
		drop_down = new JComboBox<>(doctor_names);
		JPanel panel = new JPanel();
		panel.add(drop_down);
		frame.add(panel, constraint);
		
		constraint.gridx = 0;
		constraint.gridy = 6;
	    JButton button_submit = new JButton("Add Patient to database");
		frame.add(button_submit, constraint);

		button_submit.addActionListener(event -> {
			Patient new_patient = new Patient(
					text_fname.getText(),
					text_lname.getText(),
					text_tel.getText(),
					text_dob.getText(),
					text_gender.getText().charAt(0)
			);
			new_patient.assignDoctor(doctors.get(Arrays.asList(doctor_names).indexOf(drop_down.getSelectedItem())), db);
			showConfirmationDialog("Patient added", "Patient added successfully");
			logger.logUserAddPatient(username, new_patient);
		});
		constraint.gridx = 1;
		constraint.gridy = 6;
	    JButton button_back = new JButton("Back");
		frame.add(button_back, constraint);

		button_back.addActionListener(event -> {
			frame.dispose();
			AdminPortal adminPortal = new AdminPortal(username);
			adminPortal.display();
		});
	}
}
