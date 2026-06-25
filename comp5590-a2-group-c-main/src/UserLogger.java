package src;

import java.util.logging.*;
import java.time.LocalDateTime;

public class UserLogger {

    // Create a logger instance
    private static final Logger logger = Logger.getLogger(UserLogger.class.getName());
    final LocalDateTime loginTime = LocalDateTime.now();

    public void logUserLogin(String username) {

        // Log the login attempt with user details
        logger.info("User logged in: " + username + " at " + getLoginTime());
    }
    public void logUserAddDoctor(String username , Doctor doctorAdded) {

        logger.info("User " + username + " added doctor " + doctorAdded.getFirstName() + doctorAdded.getLastName() + " at " + getLoginTime());
    }
    public void logUserAddPatient(String username, Patient patientAdded) {

        logger.info("User " + username + " added patient " + patientAdded.getFirstName() + patientAdded.getLastName() + " at " + getLoginTime());
    }
    public void logUserAssignDoctor(String username, Doctor doctorAssigned, Patient patientChanged) {
        logger.info("User " + username + " assigned doctor " + doctorAssigned.getFirstName() + " to " + patientChanged.getFirstName() + "  at " + getLoginTime());
    }

    public void logUserCreateBooking(String username, Booking bookingAdded) {
        logger.info("User " + username + " created booking " + bookingAdded.toString() + " at " + getLoginTime() );
    }
    public void logUserShowDoctors(String username) {
        logger.info("User " + username + " used show all doctors at " + getLoginTime());
    }
    public void logUserShowPatients(String username) {
        logger.info("User " + username + " used show all patients at " + getLoginTime());
    }
    public void logUserRescheduledBooking(String username, Booking oldBooking, Booking newBooking) {
        logger.info("User " + username + " rescheduled booking from " + oldBooking.toString() + " to " + newBooking.toString() + " at " + getLoginTime());
    }
    public void logUserShowedBookings(String username) {
        logger.info("User " + username + " used show all bookings at " + getLoginTime());
    }
    public void logUserLoggingOut(String username) {
        logger.info("User " + username + " logged out at " + getLoginTime());
    }



    public void logUserRemovedBooking(String username, Booking bookingRemoved) {

        logger.info("User " + username + " removed booking  " + bookingRemoved.toString() + " at " + getLoginTime());

    }

    public LocalDateTime getLoginTime(){

        return loginTime;
    }


}
