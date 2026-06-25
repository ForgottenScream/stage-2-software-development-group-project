package src;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import java.util.ArrayList;

public class AssignDoctor extends UI {
	private final JComboBox<String> drop_doctor;
    private final JComboBox<String> drop_patient;
	public final String username;

    public static void main(String[] args) {
        AssignDoctor test = new AssignDoctor("test");
		test.display();
    }

    public AssignDoctor(String username) {
        super("Assign Doctor to Patient");
        this.username = username;
        
        constraint.gridx = 0;
        constraint.gridy = 0;
	    JLabel label_doctor = new JLabel("Doctor:");
		frame.add(label_doctor, constraint);

        constraint.gridx = 1;
        ArrayList<Doctor> doctors = db.getAllDoctors();
		String[] doctor_names = new String[doctors.size()];
		for (int i = 0; i < doctors.size(); i++) {
			doctor_names[i] = String.format("%s %s", doctors.get(i).getFirstName(), doctors.get(i).getLastName());
		}
		drop_doctor = new JComboBox<>(doctor_names);
	    JPanel panel_doctor = new JPanel();
		panel_doctor.add(drop_doctor);
		frame.add(panel_doctor, constraint);

        constraint.gridx = 0;
        constraint.gridy = 1;
	    JLabel label_patient = new JLabel("Patient:");
		frame.add(label_patient, constraint);

        constraint.gridx = 1;
        ArrayList<Patient> patients = db.getAllPatients();
		String[] patient_names = new String[patients.size()];
		for (int i = 0; i < patients.size(); i++) {
			patient_names[i] = String.format("%s %s", patients.get(i).getFirstName(), patients.get(i).getLastName());
		}
		drop_patient = new JComboBox<>(patient_names);
	    JPanel panel_patient = new JPanel();
		panel_patient.add(drop_patient);
        frame.add(panel_patient, constraint);

        constraint.gridx = 0;
        constraint.gridy = 2;
	    JButton button_submit = new JButton("Assign Doctor to Patient");
        frame.add(button_submit, constraint);

        button_submit.addActionListener(event -> {
            Patient assigned_patient = patients.get(drop_patient.getSelectedIndex());
            Doctor assigned_doctor = doctors.get(drop_doctor.getSelectedIndex());
            db.changePatientsDoctor(assigned_patient, assigned_doctor);
			showConfirmationDialog("Doctor Assigned", "Doctor Assigned successfully");
            logger.logUserAssignDoctor(username, assigned_doctor, assigned_patient);
            // Store assignment messages
            db.storePatientMessage(
                String.format(
                    "NEW DOCTOR ASSIGNMENT\nYour new doctor: %s %s",
                    assigned_doctor.getFirstName(),
                    assigned_doctor.getLastName()
                ),
                assigned_patient
            );
            db.storeDoctorMessage(
                String.format(
                    "NEW PATIENT ASSIGNMENT\nYour new patient: %s %s",
                    assigned_patient.getFirstName(),
                    assigned_patient.getLastName()
                ),
                assigned_doctor
            );
        });
        constraint.gridx = 0;
        constraint.gridy = 3;
	    JButton button_back = new JButton("Back");
        frame.add(button_back, constraint);

        button_back.addActionListener(event -> {
            frame.dispose();
            AdminPortal adminPortal = new AdminPortal(username);
            adminPortal.display();
        });
    }
}
