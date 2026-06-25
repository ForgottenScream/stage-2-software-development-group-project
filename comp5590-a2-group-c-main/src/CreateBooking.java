package src;

import java.util.ArrayList;

import javax.swing.*;

public class CreateBooking extends UI {
	private final JComboBox<String> drop_patient;
	private JTextField text_doctor;
    private final JTextField text_date;
    private final JTextField text_start_time;
    private final JTextField text_end_time;
    private final JTextField text_room;
	public final String username;
    private JDialog dialog;

	public static void main(String[] args) {
        CreateBooking test = new CreateBooking("test");
        test.display();
    }
    private void createErrorDialog() {
        dialog = new JDialog(frame, "Booking failed");
        dialog.setSize(500, 100);
        dialog.setLocationRelativeTo(frame);
	    JLabel label_error = new JLabel("The entered booking overlaps with the doctors current bookings.", SwingConstants.CENTER);
        dialog.add(label_error);
    }
    private void clearInputFields() { //on failed attempts
        text_start_time.setText("");
        text_end_time.setText("");
        text_date.setText("");
        text_room.setText("");
    }

    public CreateBooking(String username) {
        super("Create a Booking for a Patient");
        this.username = username;
        createErrorDialog();

        // Select patient for the booking
	    JLabel label_patient = new JLabel("Select Patient for the booking:");
        frame.add(label_patient, constraint);

        constraint.gridx = 1;
        ArrayList<Patient> patients = db.getAllPatients();
		String[] patient_names = new String[patients.size()];
		for (int i = 0; i < patients.size(); i++) {
			patient_names[i] = String.format("%s %s", patients.get(i).getFirstName(), patients.get(i).getLastName());
		}
		drop_patient = new JComboBox<>(patient_names);
        drop_patient.addActionListener(event -> {
            Doctor display_doctor = db.getAllPatients().get(drop_patient.getSelectedIndex()).getAssignedDoctor();
            text_doctor.setEditable(true);
            text_doctor.setText(String.format("%s %s", display_doctor.getFirstName(), display_doctor.getLastName()));
            text_doctor.setEditable(false);
        });
	    JPanel panel_patient = new JPanel();
		panel_patient.add(drop_patient);
		frame.add(panel_patient, constraint);

        // Display selected patient's doctor
        constraint.gridx = 0;
        constraint.gridy = 1;
	    JLabel label_doctor = new JLabel("Doctor of the patient:");
        frame.add(label_doctor, constraint);

        constraint.gridx = 1;
        text_doctor = new JTextField();
        text_doctor.setColumns(20);
        try {
            Doctor display_doctor = db.getAllPatients().getFirst().getAssignedDoctor();
            text_doctor.setText(String.format("%s %s", display_doctor.getFirstName(), display_doctor.getLastName()));
        } catch(Exception e) {
	        throw new RuntimeException(e);
        }
        text_doctor.setEditable(false);
        frame.add(text_doctor, constraint);

        // Date of booking
        constraint.gridx = 0;
        constraint.gridy = 2;
	    JLabel label_date = new JLabel("Date of booking: (YYYY-MM-DD)");
        frame.add(label_date, constraint);

        constraint.gridx = 1;
        text_date = new JTextField();
        text_date.setColumns(20);
        frame.add(text_date, constraint);

        // Start time of booking
        constraint.gridx = 0;
        constraint.gridy = 3;
	    JLabel label_start_time = new JLabel("Start time of booking: (HH:MM:SS)");
        frame.add(label_start_time, constraint);

        constraint.gridx = 1;
        text_start_time = new JTextField();
        text_start_time.setColumns(20);
        frame.add(text_start_time, constraint);

        // End time of booking
        constraint.gridx = 0;
        constraint.gridy = 4;
	    JLabel label_end_time = new JLabel("End time of booking: (HH:MM:SS)");
        frame.add(label_end_time, constraint);

        constraint.gridx = 1;
        text_end_time = new JTextField();
        text_end_time.setColumns(20);
        frame.add(text_end_time, constraint);

        // Room number for the booking
        constraint.gridx = 0;
        constraint.gridy = 5;
	    JLabel label_room = new JLabel("Room number of booking:");
        frame.add(label_room, constraint);

        constraint.gridx = 1;
        text_room = new JTextField();
        text_room.setColumns(20);
        frame.add(text_room, constraint);

        // Submit button
        constraint.gridx = 0;
        constraint.gridy = 6;
	    JButton button_submit = new JButton("Submit");
        frame.add(button_submit, constraint);



        button_submit.addActionListener(event -> {
            Patient booking_patient = patients.get(drop_patient.getSelectedIndex());
            Doctor booking_doctor = patients.get(drop_patient.getSelectedIndex()).getAssignedDoctor();

// Add details to booking object
            Booking new_booking = new Booking(
                    text_date.getText(),
                    text_start_time.getText(),
                    text_end_time.getText(),
                    Integer.parseInt(text_room.getText()),
                    booking_patient,
                    booking_doctor
            );

// Check to see if the booking for that time slot is available
            if (!db.checkForBookings(new_booking)) {
                db.addBooking(new_booking);
                showConfirmationDialog("Booking Added", "Booking Added successfully");
                logger.logUserCreateBooking(username, new_booking);

// Store booking messages
                db.storePatientMessage(
                        String.format(
                                "YOUR BOOKING\nYour doctor: %s %s\nDate: %s\nTime: %s -> %s\nRoom: %s",
                                booking_doctor.getFirstName(),
                                booking_doctor.getLastName(),
                                text_date.getText(),
                                text_start_time.getText(),
                                text_end_time.getText(),
                                text_room.getText()
                        ),
                        booking_patient
                );
                db.storeDoctorMessage(
                        String.format(
                                "YOUR BOOKING\nYour patient: %s %s\nDate; %s\nTime: %s -> %s\nRoom: %s",
                                booking_patient.getFirstName(),
                                booking_patient.getLastName(),
                                text_date.getText(),
                                text_start_time.getText(),
                                text_end_time.getText(),
                                text_room.getText()
                        ),
                        booking_doctor
                );
            }else{
                dialog.setVisible(true);
                clearInputFields();
            }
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
