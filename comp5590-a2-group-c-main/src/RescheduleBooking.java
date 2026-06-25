package src;

import javax.swing.*;
import java.util.ArrayList;

public class RescheduleBooking extends UI {
	private final JComboBox<String> drop_booking;
	private final JTextField text_date;
	private final JTextField text_start_time;
	private final JTextField text_end_time;
	private final String username;
    private JDialog dialog;

	public static void main(String[] args) {
        RescheduleBooking test = new RescheduleBooking("test");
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
    }

    public RescheduleBooking(String username) {
        super("Reschedule a booking");
        this.username = username;

        // Info label
	    JLabel label_info = new JLabel("Please select a booking to reschedule");
        frame.add(label_info, constraint);

        // Booking label
        constraint.gridy = 1;
	    JLabel label_booking = new JLabel("Booking: ");
        frame.add(label_booking, constraint);

        // Booking dropdown
        constraint.gridx = 1;
        ArrayList<Booking> bookings = db.viewAllBookings();
        String[] booking_info = new String[bookings.size()];
		for (int i = 0; i < bookings.size(); i++) {
			booking_info[i] = String.format(
                "Doctor: %s %s | Patient: %s %s",
                bookings.get(i).getDoctorForBooking().getFirstName(),
                bookings.get(i).getDoctorForBooking().getLastName(),
                bookings.get(i).getPatientForBooking().getFirstName(),
                bookings.get(i).getPatientForBooking().getLastName()
            );
		}
		drop_booking = new JComboBox<>(booking_info);

	    JPanel panel_booking = new JPanel();
		panel_booking.add(drop_booking);
		frame.add(panel_booking, constraint);

        // Date label
        constraint.gridx = 0;
        constraint.gridy = 2;
	    JLabel label_date = new JLabel("New date: ");
        frame.add(label_date, constraint);

        // Date text box
        constraint.gridx = 1;
        text_date = new JTextField();
		text_date.setColumns(20);
		frame.add(text_date, constraint);

        // Start time label
        constraint.gridx = 0;
        constraint.gridy = 3;
	    JLabel label_start_time = new JLabel("Start time: ");
        frame.add(label_start_time, constraint);

        // Start time text box
        constraint.gridx = 1;
        text_start_time = new JTextField();
		text_start_time.setColumns(20);
		frame.add(text_start_time, constraint);

        // End time label
        constraint.gridx = 0;
        constraint.gridy = 4;
	    JLabel label_end_time = new JLabel("End time: ");
        frame.add(label_end_time, constraint);

        // End time text box
        constraint.gridx = 1;
        text_end_time = new JTextField();
		text_end_time.setColumns(20);
		frame.add(text_end_time, constraint);

        // Submit button
        constraint.gridx = 0;
        constraint.gridy = 5;
	    JButton button_submit = new JButton("Reschedule Booking");
        frame.add(button_submit, constraint);

        button_submit.addActionListener(event -> {
            Booking previous_booking = bookings.get(drop_booking.getSelectedIndex());
            Booking new_booking = new Booking(
                text_date.getText(),
                text_start_time.getText(),
                text_end_time.getText(),
                previous_booking.getRoomNo(),
                previous_booking.getPatientForBooking(),
                previous_booking.getDoctorForBooking()
            );

            if (!db.checkForBookings(new_booking)){
                db.rescheduleBooking(previous_booking, new_booking);
                logger.logUserRescheduledBooking(username,previous_booking,new_booking);
                db.storePatientMessage(
                        String.format(
                                "YOUR BOOKING IS NOW\nYour doctor: %s %s\nDate: %s\nTime: %s -> %s\nRoom: %s",
                                new_booking.getDoctorForBooking().getFirstName(),
                                new_booking.getDoctorForBooking().getLastName(),
                                new_booking.getDate(),
                                new_booking.getTime(),
                                new_booking.getEndTime(),
                                new_booking.getRoomNo()
                        ),
                        new_booking.getPatientForBooking()
                );
                db.storeDoctorMessage(
                String.format(
                        "YOUR BOOKING\nYour patient: %s %s\nDate; %s\nTime: %s -> %s\nRoom: %s",
                        new_booking.getPatientForBooking().getFirstName(),
                        new_booking.getPatientForBooking().getLastName(),
                        new_booking.getDate(),
                        new_booking.getTime(),
                        new_booking.getEndTime(),
                        new_booking.getRoomNo()
                ),       new_booking.getDoctorForBooking());

            }else{
                dialog.setVisible(true);
                clearInputFields();
            }
        });

        // Back button
		constraint.gridx = 1;
	    JButton button_back = new JButton("Back");
		frame.add(button_back, constraint);

		button_back.addActionListener(event -> {
			AdminPortal adminPortal = new AdminPortal(this.username);
			adminPortal.display();
            frame.dispose();
		});
    }
}
