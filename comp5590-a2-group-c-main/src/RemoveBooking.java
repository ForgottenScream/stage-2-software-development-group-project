package src;

import javax.swing.*;
import java.util.ArrayList;

public class RemoveBooking extends UI {
	private final JComboBox<String> drop_booking;
	private final String username;

    public static void main(String[] args) {
        RemoveBooking test = new RemoveBooking("test");
		test.display();
    }

    public RemoveBooking(String username) {
        super("Remove a booking");
        this.username = username;

        // Info label
	    JLabel label_info = new JLabel("Please select a booking to remove");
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

        // Submit button
        constraint.gridx = 0;
        constraint.gridy = 2;
	    JButton button_submit = new JButton("Remove Booking");
        frame.add(button_submit, constraint);

        button_submit.addActionListener(event -> {
            db.removeBooking(bookings.get(drop_booking.getSelectedIndex()));
            Booking removed_booking = bookings.get(drop_booking.getSelectedIndex());
			showConfirmationDialog("Booking Removed", "Booking Removed successfully");
            logger.logUserRemovedBooking(username,removed_booking);
            db.storePatientMessage("Your booking at " + removed_booking.getDate() +  " " + removed_booking.getTime() +  "  has been cancelled", removed_booking.getPatientForBooking());
            db.storeDoctorMessage("Your bookinat " + removed_booking.getDate() +  " " + removed_booking.getTime() +  "  has been cancelled", removed_booking.getDoctorForBooking());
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
