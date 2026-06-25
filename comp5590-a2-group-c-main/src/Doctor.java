package src;
import java.util.ArrayList;

/**
 * This class initialises the object 'Doctor' which is used to process the doctors' data as it is inputted into our interface.
 * This is useful as we can then enforce methods that format the data either towards the database or to the interface.
 */
public class Doctor extends Role {
    private String background;

    public Doctor (String firstname, String lastname, String phoneNumber, String background) {
        super (firstname, lastname, phoneNumber);
        this.background = background;

    }

    public String getBackground() {return background;}

    public void setBackground(String background) {this.background = background;}

    public String[] toArray() {
	    return new String[] {this.getFirstName(),getLastName(),getPhoneNumber(),getBackground()};
    }

    public void viewAllDoctors(Database db) {
        ArrayList<Doctor> doctorArrayList = db.getAllDoctors();
        for (Doctor doctor : doctorArrayList) {
            System.out.println(doctor.getFirstName());
            System.out.println(doctor.getLastName());
            System.out.println(doctor.getPhoneNumber());
            System.out.println(doctor.getBackground());
            System.out.println();
        }
    }
}
