package test;
import org.junit.jupiter.api.*;
import src.Doctor;
import src.Database;

class DoctorTest {
    private static Database testDatabase;
    private static Doctor doctor;
    public DoctorTest() {

    }
    @BeforeAll
    static void setup() {
        doctor = new Doctor("Indiana", "Jones", "00003 111111", "Cardiologist");
        testDatabase = new Database();
        testDatabase.setUpDB();
        testDatabase.addDoctor(doctor);
    }


    @Test
    void getFirstName() {
        Assertions.assertEquals("Indiana", doctor.getFirstName());
    }

	@Test
    void getLastName() {
        Assertions.assertEquals("Jones", doctor.getLastName());
    }

	@Test
    void getPhoneNumber() {
        Assertions.assertEquals("00003 111111", doctor.getPhoneNumber());
    }

	@Test
    void getBackground() {
        Assertions.assertEquals("Cardiologist", doctor.getBackground());
    }

	@Test
    void testViewAllDoctors() {
        doctor.viewAllDoctors(testDatabase);
        Assertions.assertEquals(doctor.getFirstName(), testDatabase.getAllDoctors().getLast().getFirstName(), "Show All Doctors");
    }
}