package test;
import org.junit.jupiter.api.*;
import src.Doctor;
import src.Patient;
import src.Database;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * This test class will use a mock database and create a doctor and patient object, assign one to another
 * and test to see if they are present in the database as well as test the messages that should be generated.
 * @author Leo Morais De Souza
 */
public class PatientTest {
	private static Database Database;
	private Doctor mockNewDoctor;
	private Patient patient;

	@BeforeAll
	static void setup() {
		Database = new Database();
		Database.setUpDB();
	}
	@Test
	void testAssignDoctor() {
		Doctor mockDoctor = new Doctor("John", "Wick", "04285 215367", "Complicated");
		mockNewDoctor = new Doctor("James", "Bond", "07732 456711", "Complicated");

		patient = new Patient("Jane", "Smith", "09351 837359", "2000-02-01", 'F');
		Database.addDoctor(mockDoctor);
		int dbSize = Database.getAllPatients().size();
		patient.assignDoctor(mockDoctor, Database);

		Assertions.assertEquals(dbSize + 1, Database.getAllPatients().size());
		Assertions.assertEquals(patient.getPhoneNumber(), Database.getAllPatients().get(dbSize).getPhoneNumber());

		String expectedPatientMessage = "Message to Jane: You have been assigned to Dr. John Wick.";
		String expectedDoctorMessage = "Message to Dr. John Wick: Jane Smith has been assigned to you.";

		Assertions.assertEquals(expectedPatientMessage, Database.getPatientsMessages(patient).getFirst(),
				"Message not as expected: " + "\n" + "Expected: " + expectedDoctorMessage
				+ "\n" +  "Actual: " + Database.getPatientsMessages(patient).getFirst());
		Assertions.assertEquals(expectedDoctorMessage, Database.getDoctorsMessages(mockDoctor).getFirst());
	}

	@Test
	void testChangeDoctor() {
		mockNewDoctor = new Doctor("James", "Bond", "07732 456782", "Complicated");
		patient = new Patient("Jane", "Smith", "09351 837359", "2000-02-01", 'F');

		Database.addDoctor(mockNewDoctor);

		patient.changeDoctor(mockNewDoctor, Database);

		Assertions.assertEquals(mockNewDoctor.getPhoneNumber(), patient.getAssignedDoctor().getPhoneNumber(),
				"Wrong Phone Number: " + "\n" + "Expected: " + mockNewDoctor.getPhoneNumber() + "\n" + "Actual: " + patient.getAssignedDoctor().getPhoneNumber());
		Assertions.assertEquals(mockNewDoctor.getPhoneNumber(), Database.getPatientsDoctor(patient).getPhoneNumber(),
				"Wrong phone number: " + "\n" + "Expected: " + mockNewDoctor.getPhoneNumber() + "\n" + "Actual: " + Database.getPatientsDoctor(patient).getPhoneNumber());

		String expectedPatientMessage = "Message to Jane: Your doctor has been changed to Dr. James Bond.";
		String expectedDoctorMessage = "Message to Dr. James Bond: Jane Smith has been assigned to you.";

		Assertions.assertEquals(expectedPatientMessage, Database.getPatientsMessages(patient).getLast(),
				"Messages do not match: " + "\n" + "Expected: " + expectedDoctorMessage + "\n" +  "Actual: " + Database.getPatientsMessages(patient).getLast() );
		Assertions.assertEquals(expectedDoctorMessage, Database.getDoctorsMessages(mockNewDoctor).getLast(),
				"Messages do not match: " + "\n" + "Expected: " + expectedDoctorMessage + "\n" +  "Actual: " + Database.getDoctorsMessages(mockNewDoctor) );
	}
	@Test
	void testViewAllPatients() {
		patient = new Patient("Jane", "Smith", "09351 837359", "2000-02-01", 'F');

		patient.viewAllPatients(Database);
		assertEquals(patient.getFirstName(), Database.getAllPatients().getLast().getFirstName());
	}
}
