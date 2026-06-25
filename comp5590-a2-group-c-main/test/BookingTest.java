package test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import src.Database;
import src.Doctor;
import src.Patient;
import src.Booking;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BookingTest {
    private static Database db;
    @BeforeAll
    static void setup() {
        db = new Database();
        db.setUpDB();
    }

    @Test
    void testBookingCreation() {
        Patient patient = new Patient("Jane", "Smith", "09352 837352", "2000-02-01", 'F');
        Doctor doctor = new Doctor("Indiana", "Jones", "00000 111111", "Cardiologist");
        Booking booking = new Booking("2025-03-13", "16:00:00", "17:00:00", 101, patient, doctor);

        assertEquals("2025-03-13", booking.getDate());
        assertEquals("16:00:00", booking.getTime());
        assertEquals(101, booking.getRoomNo());
        assertEquals(patient, booking.getPatientForBooking());
        assertEquals(doctor, booking.getDoctorForBooking());
    }
    @Test
    void testValidDateAndTimeFormat() {

        String validDate = "2025-03-20";
        String validTimeStart = "14:30:00";
        String validTimeEnd = "15:30:00";

        Patient mockPatient = new Patient("Jane", "Smith", "09352 837352", "2000-02-01", 'F');
        Doctor mockDoctor = new Doctor("Indiana", "Jones", "00000 111111", "Cardiologist");

        assertDoesNotThrow(() -> new Booking(validDate, validTimeStart, validTimeEnd, 101, mockPatient, mockDoctor),"Invalid date format");

    }

    @Test
    void testInvalidDateFormat() {

        String invalidDate = "20-03-2025";
        String validTimeStart = "14:30:00";
        String validTimeEnd = "15:30:00";

        Patient mockPatient = new Patient("Jane", "Smith", "09352 837352", "2000-02-01", 'F');
        Doctor mockDoctor = new Doctor("Indiana", "Jones", "00000 111111", "Cardiologist");

        assertThrows(IllegalArgumentException.class,
                () -> new Booking(invalidDate, validTimeStart, validTimeEnd, 101, mockPatient, mockDoctor),
                "Invalid date format"
        );

    }

    @Test
    void testInvalidTimeFormat() {
        String validDate = "2025-03-20";
        String invalidTimeStart = "2:30 PM";
        String invalidTimeEnd = "15:30:00";

        Patient mockPatient = new Patient("Jane", "Smith", "09352 837352", "2000-02-01", 'F');
        Doctor mockDoctor = new Doctor("Indiana", "Jones", "00000 111111", "Cardiologist");

        assertThrows(IllegalArgumentException.class,
                () -> new Booking(validDate, invalidTimeStart, invalidTimeEnd, 101, mockPatient, mockDoctor),
                "Invalid time format"
        );
    }

    @Test
    void testInvalidDateAndTimeFormat() {

        String invalidDate = "March 20, 2025";
        String invalidTimeStart = "14-30-00";
        String invalidTimeEnd = "15-30-00";

        Patient mockPatient = new Patient("Jane", "Smith", "09352 837352", "2000-02-01", 'F');
        Doctor mockDoctor = new Doctor("Indiana", "Jones", "00000 111111", "Cardiologist");


        assertThrows(IllegalArgumentException.class,
                () -> new Booking(invalidDate, invalidTimeStart, invalidTimeEnd,101, mockPatient, mockDoctor), "Invalid date and time format"

        );

    }

    @Test
    void testRescheduleBooking(){
        Doctor mockDoctor = db.getAllDoctors().getFirst();
        Booking mockBooking = db.viewAllBookingsDoctor(mockDoctor).getFirst();
        Booking mockNewBooking;

        mockBooking.rescheduleBooking(db, "2025-03-27", "15:00:00", "16:00:00");
        mockNewBooking = db.viewAllBookingsDoctor(mockDoctor).getLast();

        assertEquals("2025-03-27", mockNewBooking.getDate());
        assertEquals("15:00:00", mockNewBooking.getTime());
        assertEquals("16:00:00", mockNewBooking.getEndTime());
    }

    @Test
    void testRemoveBooking(){
        Doctor mockDoctor = db.getAllDoctors().getFirst();
        Patient mockPatient = db.getAllPatients().getFirst();
        Booking mockBooking = new Booking("2025-04-01", "10:00:00", "11:00:00", 2, mockPatient, mockDoctor);
        db.addBooking(mockBooking);

        mockBooking.removeBooking(db);
        Assertions.assertNotEquals(mockBooking, db.getAllDoctors().getLast());
    }


}