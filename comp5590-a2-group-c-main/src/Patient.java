package src;

import java.util.ArrayList;

/**
 * This class initialises the object 'Patient' which is used to process the patients' data as it is inputted into our interface.
 * This is useful as we can then enforce methods that format the data, ready to be stored in the database.
 * @author Leo Morais De Souza
 */
public class Patient extends Role{
        private String dateOfBirth;
        private Character gender;
        private Doctor assignedDoctor;
    
        public Patient (String firstName, String lastName, String phoneNumber, String dateOfBirth, Character gender) {
            super(firstName, lastName, phoneNumber);
            this.dateOfBirth = dateOfBirth;
            this.gender = gender;
        }

    /**
     * Following methods are getters and setters for the parameters from the constructor.
     */
    public String getDateOfBirth() {return dateOfBirth;}
    
        public void setDateOfBirth(String dateOfBirth) {this.dateOfBirth = dateOfBirth;}
    
        public Character getGender() {return gender;}
    
        public void setGender(Character gender) {this.gender = gender;}

        public Doctor getAssignedDoctor() {return assignedDoctor;}

        public void setAssignedDoctor(Doctor assignedDoctor) {this.assignedDoctor = assignedDoctor;}

    /**
     * This method assigns a doctor to a patient and sends a confirmation message to both the patient and doctor.
     * @param doctorToAssign the doctor that will be assigned to the patient
     * @param db the database where the doctor will be fetched from
     */
    public void assignDoctor(Doctor doctorToAssign, Database db) {
            this.assignedDoctor = doctorToAssign;

            db.enterNewPatient(this, assignedDoctor);

            String patientMessage = "Message to " + this.getFirstName() + ": " + "You have been assigned to Dr. " + doctorToAssign.getFirstName() + " " + doctorToAssign.getLastName() + ".";
            String doctorMessage =  "Message to Dr. " + doctorToAssign.getFirstName() + " " + doctorToAssign.getLastName() + ": " + this.getFirstName() + " " + this.getLastName() + " has been assigned to you.";

            db.storePatientMessage(patientMessage, this);
            db.storeDoctorMessage(doctorMessage, doctorToAssign);
    }

    /**
     * This method changes the doctor assigned to a patient and sends a confirmation message to both the patient and new doctor.
     * @param doctorToAssign the new doctor that will be assigned to the patient
     * @param db the database where the doctor will be fetched from
     * @author Joseph Ayling
     */
    public void changeDoctor(Doctor doctorToAssign, Database db) {
        this.assignedDoctor = doctorToAssign;

        // changing doctor in db and on object
        setAssignedDoctor(doctorToAssign);
        db.changePatientsDoctor(this, doctorToAssign);

        // sending message
        String patientMessage = "Message to " + this.getFirstName() + ": " + "Your doctor has been changed to Dr. " + assignedDoctor.getFirstName() + " " + assignedDoctor.getLastName() + ".";
        String doctorMessage =  "Message to Dr. " + doctorToAssign.getFirstName() + " " + doctorToAssign.getLastName() + ": " + this.getFirstName() + " " + this.getLastName() + " has been assigned to you.";

        db.storePatientMessage(patientMessage, this);
        db.storeDoctorMessage(doctorMessage, assignedDoctor);
    }

    public String[] toArray() {
	    return new String[] {this.getFirstName(),getLastName(),getPhoneNumber(),getDateOfBirth(),getGender().toString()};
    }

    public void viewAllPatients(Database db) {
        ArrayList<Patient> patientArrayList = db.getAllPatients();
        for (Patient patient : patientArrayList) {
            System.out.println(patient.getFirstName());
            System.out.println(patient.getLastName());
            System.out.println(patient.getPhoneNumber());
            System.out.println(patient.getDateOfBirth());
            System.out.println(patient.getGender());
        }
    }
}
