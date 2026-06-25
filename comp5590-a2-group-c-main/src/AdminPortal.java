package src;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;


public class AdminPortal extends UI {

	// Other fields
	final Database db;
	AddDoctor add_doctor;
	AddPatient add_patient;
	AssignDoctor assign_doctor;
	CreateBooking create_booking;
	ShowDoctors show_doctors;
	ShowPatients show_patients;
	RemoveBooking remove_booking;
	RescheduleBooking reschedule_booking;
	ShowBookings show_bookings;
	public final String username;

	private JTable messagesTable;

	public static void main(String[] args) {
		AdminPortal test = new AdminPortal("test");
		test.display();
	}


    public AdminPortal(String username) {
	    super("Admin Portal");
	    this.username = username;
	    logger = new UserLogger();

	    db = new Database();

	    frame.setLayout(new GridBagLayout());
	    GridBagConstraints constraint = new GridBagConstraints();
	    constraint.fill = GridBagConstraints.BOTH;

	    createMessagesTable();

	    //adding messages to the table
	    constraint.gridx = 0;
	    constraint.gridy = 0;
	    constraint.weightx = 0.5;
	    constraint.weighty = 1.0;
	    frame.add(new JScrollPane(messagesTable), constraint);

	    // Adding some spacing/padding around the buttons
	    constraint.insets = new Insets(5, 10, 5, 10);
	    constraint.weightx = 0.5;

	    addButtons(constraint);
    }
	private void createMessagesTable() {
		DefaultTableModel messagesTableModel = new DefaultTableModel(new String[]{"Messages"}, 0);

		messagesTable = new JTable(messagesTableModel);

		List<String> messages = db.getUsersMessages(username);
		for (String message : messages) {
			messagesTableModel.addRow(new String[]{message});
		}

	}

	private void addButtons(GridBagConstraints constraint) {
		// Add Doctor Button
		constraint.gridy = 1;
	    JButton button_add_doctor = new JButton("Add Doctor");
		frame.add(button_add_doctor, constraint);
		
		button_add_doctor.addActionListener(event -> {
			add_doctor = new AddDoctor(username);
			add_doctor.display();
			frame.dispose();
		});

   		// Add Patient Button
		constraint.gridy = 2;
	    JButton button_add_patient = new JButton("Add Patient");
		frame.add(button_add_patient, constraint);
		
		button_add_patient.addActionListener(event -> {
			add_patient = new AddPatient(username);
			add_patient.display();
			frame.dispose();
		});

		// Assign Doctor to Patient button
		constraint.gridy = 3;
	    JButton button_assign_doctor = new JButton("Assign Doctor to a Patient");
		frame.add(button_assign_doctor, constraint);
		
		button_assign_doctor.addActionListener(event -> {
			assign_doctor = new AssignDoctor(username);
			assign_doctor.display();
			frame.dispose();
		});

		// Create booking button
		constraint.gridy = 4;
	    JButton button_create_booking = new JButton("Create a booking");
		frame.add(button_create_booking, constraint);

		button_create_booking.addActionListener(event -> {
			create_booking = new CreateBooking(username);
			create_booking.display();
			frame.dispose();
		});


		// Show all Doctors Button
		constraint.gridy = 5;
	    JButton button_show_doctors = new JButton("Show all Doctors");
		frame.add(button_show_doctors, constraint);
		
		button_show_doctors.addActionListener(event -> {
			show_doctors = new ShowDoctors(username);
			show_doctors.display();
			frame.dispose();
		});

		// Show all Patients Button
	    constraint.gridy = 6;
	    JButton button_show_patients = new JButton("Show all Patients");
		frame.add(button_show_patients, constraint);

		button_show_patients.addActionListener(event -> {
			show_patients = new ShowPatients(username);
			show_patients.display();
			frame.dispose();
		});

		// Remove booking
		constraint.gridy = 7;
	    JButton button_remove_booking = new JButton("Remove a booking");
		frame.add(button_remove_booking, constraint);

		button_remove_booking.addActionListener(event -> {
			remove_booking = new RemoveBooking(username);
			remove_booking.display();
			frame.dispose();
		});

		// Reschedule booking
		constraint.gridy = 8;
	    JButton button_reschedule_booking = new JButton("Reschedule a booking");
		frame.add(button_reschedule_booking, constraint);

		button_reschedule_booking.addActionListener(event -> {
			reschedule_booking = new RescheduleBooking(username);
			reschedule_booking.display();
			frame.dispose();
		});

		// Show bookings
		constraint.gridy = 9;
	    JButton button_show_bookings = new JButton("Show bookings");
		frame.add(button_show_bookings, constraint);

		button_show_bookings.addActionListener(event -> {
			show_bookings = new ShowBookings(username);
			show_bookings.display();
			frame.dispose();
		});

		// Logout Button
		constraint.gridx = 0;
		constraint.gridy = 10;
	    JButton button_logout = new JButton("Logout");
		frame.add(button_logout, constraint);

		button_logout.addActionListener(event -> {
			frame.dispose();
			logger.logUserLoggingOut(username);
			Login login = new Login();
			login.display();
		});
    }
}
