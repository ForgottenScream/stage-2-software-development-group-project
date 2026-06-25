package src;

import javax.swing.*;
import java.awt.*;

public class ShowPatients extends UI {
    public final String username;

	public static void main(String[] args) {
        ShowPatients test = new ShowPatients("test");
        test.display();
    }

    public ShowPatients(String username) {
        super("Display Patients");
        this.username = username;
        
        // Get info on all patients
        logger.logUserShowPatients(username);
        Patient[] patients = new Patient[db.getAllPatients().size()];
        patients = db.getAllPatients().toArray(patients);
        Object[][] patients_info = new String[db.getAllPatients().size()][db.getAllPatients().getFirst().toArray().length];
        for (int i = 0; i < patients.length; i ++) {
            patients_info[i] = patients[i].toArray();
        }

        // Create column names
        Object[] column_names = {"First Name", "Last Name", "Telephone Number", "Date of Birth", "Gender"};

        // Create table
	    // JFrame fields
	    JTable table_patients = new JTable(patients_info, column_names);

        // Create JScrollPane
	    JScrollPane scroll_patients = new JScrollPane(table_patients);
        scroll_patients.setPreferredSize(new Dimension(700, 400));
        frame.add(scroll_patients, constraint);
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
