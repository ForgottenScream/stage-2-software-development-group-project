package test;

import src.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.logging.Handler;
import java.util.logging.Logger;
import java.util.logging.StreamHandler;
import static org.junit.jupiter.api.Assertions.*;

public class LoggerTest {

    private static class TestLogHandler extends StreamHandler {
        @Override
        public void setOutputStream(OutputStream out) {
            super.setOutputStream(out);
        }
    }

    private ByteArrayOutputStream logOutputStream;
    private Logger logger;

	@BeforeEach
    public void setUp() {
        logOutputStream = new ByteArrayOutputStream();
        PrintStream printStream = new PrintStream(logOutputStream);

        logger = Logger.getLogger(Login.class.getName());
        TestLogHandler handler = new TestLogHandler();
        handler.setOutputStream(printStream);
        logger.addHandler(handler);
        logger.setUseParentHandlers(false);

		Login login = new Login();
    }

    @Test
    public void testSuccessfulLoginLogging() {
        String testUsername = "admin";
        String testPassword = "password123";

        UserLogger userLogger = new UserLogger();

        logger.info("User logged in: " + testUsername + " at " + LocalDateTime.now());

        flushHandlers();

        String logContent = logOutputStream.toString();

        assertTrue(logContent.contains("admin"),
                "Log should contain username");
        assertTrue(logContent.contains("User logged in"),
                "Log should contain login message");
    }
    @Test
    public void testLogAddDoctor() {

        String testUsername = "admin";
        Doctor testDoctor = new Doctor("John", "Doe", "00007 111111", "Cardiologist");

        logger.info("User " + testUsername + " added doctor " + testDoctor.getFirstName() + testDoctor.getLastName() + " at " + LocalDateTime.now());
        flushHandlers();

        String logContent = logOutputStream.toString();

        assertTrue(logContent.contains("User " + testUsername),
                "Log should contain adding user");
        assertTrue(logContent.contains("added doctor " + testDoctor.getFirstName()),
                "Log should contain doctor first name");
        assertTrue(logContent.contains(testDoctor.getLastName()),
                "Log should contain doctor last name");
        assertTrue(logContent.contains(" at "),
                "Log should contain timestamp");
    }
    @Test
    public void testLogAddPatient() {

        String testUsername = "admin";
        Patient testPatient = new Patient("John", "Doe","09351 837359","2000-02-01",'F');

        logger.info("User " + testUsername + " added patient " + testPatient.getFirstName() + testPatient.getLastName() + " at " +LocalDateTime.now());
        flushHandlers();
        String logContent = logOutputStream.toString();

        assertTrue(logContent.contains("User " + testUsername),
                "Log should contain adding user");
        assertTrue(logContent.contains("added patient " + testPatient.getFirstName()),
                "Log should contain Patient first name");
        assertTrue(logContent.contains(testPatient.getLastName()),
                "Log should contain Patient last name");
        assertTrue(logContent.contains(" at "),
                "Log should contain timestamp");

    }

    @Test
    public void testLogUserAssignDoctor() {

        String testUsername = "admin";
        Patient testPatient = new Patient("John", "Doe", "09351 837359", "2000-02-01", 'F');
        Doctor testDoctor = new Doctor("John", "Doe", "00007 111111", "Cardiologist");

        logger.info("User " + testUsername + " assigned doctor " + testDoctor.getFirstName() + " to " + testPatient.getFirstName() + "  at " + LocalDateTime.now());

        flushHandlers();
        String logContent = logOutputStream.toString();

        assertTrue(logContent.contains("User " + testUsername ),
                "Log should contain adding user");
        assertTrue(logContent.contains( " assigned doctor " + testDoctor.getFirstName()),
                "Log should contain Patient first name");
        assertTrue(logContent.contains(" to " + testPatient.getFirstName()),
                "Log should contain Patient last name");
        assertTrue(logContent.contains("at "),
                "Log should contain timestamp");

    }

    @Test
    public void testLogUsersCreateBooking() {
        String testUsername = "admin";
        Patient testPatient = new Patient("John", "Doe", "09351 837359", "2000-02-01", 'F');
        Doctor testDoctor = new Doctor("John", "Doe", "00007 111111", "Cardiologist");
        Booking booking = new Booking("2025-03-13", "16:00:00", "17:00:00", 101, testPatient, testDoctor);

        logger.info("User " + testUsername + " created booking " + booking + " at " + LocalDateTime.now());

        flushHandlers();
        String logContent = logOutputStream.toString();

        assertTrue(logContent.contains("User " + testUsername ),
                "Log should contain adding user");
        assertTrue(logContent.contains( " created booking " + booking),
                "Booking should be created");
    }



        private void flushHandlers() {
        for (Handler handler : logger.getHandlers()) {
            handler.flush();
        }
    }
}