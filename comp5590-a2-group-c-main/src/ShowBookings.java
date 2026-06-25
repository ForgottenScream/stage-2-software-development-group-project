package src;

import java.util.ArrayList;

import javax.swing.*;
import java.awt.*;

public class ShowBookings extends UI {
	private final JComboBox<String> drop_doctor;
	private final JComboBox<String> drop_patient;
	private final JComboBox<String> drop_month;
	private final JComboBox<String> drop_year;
	private final String username;
    
    public static void main(String[] args) {
        ShowBookings test = new ShowBookings("test");
		test.display();
    }

    public ShowBookings(String username) {
        super("Display Bookings");
        this.username = username;

        // Info label
	    JLabel label_info = new JLabel("Select an option below to display bookings by.");
		frame.add(label_info, constraint);

        // Doctor label
        constraint.gridy = 1;
	    JLabel label_doctor = new JLabel("To display the bookings for a specific doctor, select them below and click the button.");
		frame.add(label_doctor, constraint);

        // Doctor dropdown box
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

        // Sort by Doctor button
        constraint.gridx = 3;
	    JButton button_doctor = new JButton("View bookings by doctor");
        frame.add(button_doctor, constraint);

        button_doctor.addActionListener(event -> {
            ShowBookingsByDoctor bookings_doctor = new ShowBookingsByDoctor(username, doctors.get(drop_doctor.getSelectedIndex()));
            bookings_doctor.display();
            logger.logUserShowedBookings(username);
            frame.dispose();
        });

        // Patient label
        constraint.gridx = 0;
        constraint.gridy = 2;
	    JLabel label_patient = new JLabel("To display the bookings for a specific patient, select them below and click the button.");
		frame.add(label_patient, constraint);

        // Patient dropdown box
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

        // Sort by patient button
        constraint.gridx = 3;
	    JButton button_patient = new JButton("View bookings by patient");
        frame.add(button_patient, constraint);

        button_patient.addActionListener(event -> {
            ShowBookingsByPatient bookings_patient = new ShowBookingsByPatient(username, patients.get(drop_patient.getSelectedIndex()));
            bookings_patient.display();
            logger.logUserShowedBookings(username);

            frame.dispose();
        });

        // Date label
        constraint.gridx = 0;
        constraint.gridy = 3;
	    JLabel label_date = new JLabel("To display the bookings on a specific, select them below and click the button.");
		frame.add(label_date, constraint);

        // Month dropdown box
        constraint.gridx = 1;
        String[] months = {
            "January",
            "February",
            "March",
            "April",
            "May",
            "June",
            "July",
            "August",
            "September",
            "October",
            "November",
            "December"
        };
        drop_month = new JComboBox<>(months);
	    JPanel panel_month = new JPanel();
		panel_month.add(drop_month);
		frame.add(panel_month, constraint);

        // Year dropdown box
        constraint.gridx = 2;
        String[] years = {
            "2000", "2001", "2002", "2003", "2004", "2005", "2006", "2007", "2008", "2009", "2010", "2011", "2012", "2013", "2014", "2015", "2016", "2017", "2018", "2019", "2020", "2021", "2022", "2023", "2024", "2025", "2026", "2027", "2028", "2029", "2030",
        };
        drop_year = new JComboBox<>(years);
	    JPanel panel_year = new JPanel();
		panel_year.add(drop_year);
		frame.add(panel_year, constraint);

        // Sort by date button
        constraint.gridx = 3;
	    JButton button_date = new JButton("View bookings by date");
        frame.add(button_date, constraint);

        button_date.addActionListener(event -> {
            ShowBookingsByDate bookings_date = new ShowBookingsByDate(username, drop_month.getSelectedIndex() + 1, drop_year.getSelectedIndex() + 2000);
            bookings_date.display();
            logger.logUserShowedBookings(username);

            frame.dispose();
        });

        // Back button
        constraint.gridx = 0;
        constraint.gridy = 4;
	    JButton button_back = new JButton("Back");
        frame.add(button_back, constraint);

        button_back.addActionListener(event -> {
            AdminPortal adminPortal = new AdminPortal(this.username);
			adminPortal.display();
            frame.dispose();
        });
    }
}


class ShowBookingsByDoctor extends UI {
	private final String username;

    public ShowBookingsByDoctor(String username, Doctor doctor) {
        super("Display bookings - by doctor");
        this.username = username;

        // Info label
	    JLabel label_doctor = new JLabel(String.format("All bookings associated with Dr. %s %s: ", doctor.getFirstName(), doctor.getLastName()));
        frame.add(label_doctor, constraint);

        // Display bookings
        constraint.gridy = 1;
        Booking[] bookings = new Booking[db.viewAllBookingsDoctor(doctor).size()];
        bookings = db.viewAllBookingsDoctor(doctor).toArray(bookings);
        Object[][] booking_info = new String[db.viewAllBookingsDoctor(doctor).size()][db.viewAllBookingsDoctor(doctor).getFirst().toArray().length];
        for (int i = 0; i < bookings.length; i ++) {
            booking_info[i] = bookings[i].toArray();
        }

        // Create column names
        Object[] column_names = {"Date", "Start Time", "End Time", "Room Number", "Patient Name", "Doctor Name"};

        // Create table
	    JTable table_bookings = new JTable(booking_info, column_names);

        // Create JScrollPane
	    JScrollPane pane_bookings = new JScrollPane(table_bookings);
        pane_bookings.setPreferredSize(new Dimension(900, 500));
        frame.add(pane_bookings, constraint);

        // Back Button
        constraint.gridy = 2;
	    JButton button_back = new JButton("Back");
        frame.add(button_back, constraint);

        button_back.addActionListener(event -> {
            ShowBookings showBookings = new ShowBookings(this.username);
            showBookings.display();
            frame.dispose();
        });
    }
}


class ShowBookingsByPatient extends UI {
	private String username;

    public ShowBookingsByPatient(String username, Patient patient) {
        super("Display bookings - by patient");
        this.username = username;

        // Info label
	    JLabel label_patient = new JLabel("To view all bookings associated to a patient, please select them below");
        frame.add(label_patient, constraint);

        // Display bookings
        constraint.gridy = 1;
        Booking[] bookings = new Booking[db.viewAllBookingsPatient(patient).size()];
        bookings = db.viewAllBookingsPatient(patient).toArray(bookings);
        Object[][] booking_info = new String[db.viewAllBookingsPatient(patient).size()][db.viewAllBookingsPatient(patient).getFirst().toArray().length];
        for (int i = 0; i < bookings.length; i ++) {
            booking_info[i] = bookings[i].toArray();
        }

        // Create column names
        Object[] column_names = {"Date", "Start Time", "End Time", "Room Number", "Patient Name", "Doctor Name"};

        // Create table
	    JTable table_bookings = new JTable(booking_info, column_names);

        // Create JScrollPane
	    JScrollPane pane_bookings = new JScrollPane(table_bookings);
        pane_bookings.setPreferredSize(new Dimension(900, 500));
        frame.add(pane_bookings, constraint);

        // Back Button
        constraint.gridy = 2;
	    JButton button_back = new JButton("Back");
        frame.add(button_back, constraint);

        button_back.addActionListener(event -> {
            ShowBookings showBookings = new ShowBookings(this.username);
            showBookings.display();
            frame.dispose();
        });
    }
}


class ShowBookingsByDate extends UI {
	private final String username;

    public ShowBookingsByDate(String username, int month, int year) {
        super("Display bookings - by date");
        this.username = username;

        // Info label
	    JLabel label_info = new JLabel("To view all bookings scheduled for a specific date, please select them below");
        frame.add(label_info, constraint);

        // Display bookings
        constraint.gridy = 1;
        Booking[] bookings = new Booking[db.viewAllBookingsDate(month, year).size()];
        bookings = db.viewAllBookingsDate(month, year).toArray(bookings);
        Object[][] booking_info = new String[db.viewAllBookingsDate(month, year).size()][db.viewAllBookingsDate(month, year).getFirst().toArray().length];
        for (int i = 0; i < bookings.length; i ++) {
            booking_info[i] = bookings[i].toArray();
        }
        // Create column names
        Object[] column_names = {"Date", "Start Time", "End Time", "Room Number", "Patient Name", "Doctor Name"};
        // Create table
	    JTable table_bookings = new JTable(booking_info, column_names);
        // Create JScrollPane
	    JScrollPane pane_bookings = new JScrollPane(table_bookings);
        pane_bookings.setPreferredSize(new Dimension(900, 500));
        frame.add(pane_bookings, constraint);

        // Back Button
        constraint.gridy = 2;
	    JButton button_back = new JButton("Back");
        frame.add(button_back, constraint);

        button_back.addActionListener(event -> {
            ShowBookings showBookings = new ShowBookings(this.username);
            showBookings.display();
            frame.dispose();
        });
    }
}
