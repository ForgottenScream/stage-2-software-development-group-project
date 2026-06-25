package src;

import javax.swing.*;
import java.awt.Dimension;

public class ShowDoctors extends UI {
    public final String username;

	public static void main(String[] args) {
        ShowDoctors test = new ShowDoctors("test");
        test.display();
    }

    public ShowDoctors(String username) {
        super("Display Doctors");
        this.username = username;
        
        // Get info on all doctors
        logger.logUserShowDoctors(username);
        Doctor[] doctors = new Doctor[db.getAllDoctors().size()];
        doctors = db.getAllDoctors().toArray(doctors);
        Object[][] doctor_info = new String[db.getAllDoctors().size()][db.getAllDoctors().getFirst().toArray().length];
        for (int i = 0; i < doctors.length; i ++) {
            doctor_info[i] = doctors[i].toArray();
        }

        // Create column names
        Object[] column_names = {"First Name", "Last Name", "Telephone Number", "Background"};

        // Create table
	    JTable table_doctors = new JTable(doctor_info, column_names);

        // Create JScrollPane
	    JScrollPane scroll_doctors = new JScrollPane(table_doctors);
        scroll_doctors.setPreferredSize(new Dimension(700, 400));
        frame.add(scroll_doctors, constraint);
        
        // Back button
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
