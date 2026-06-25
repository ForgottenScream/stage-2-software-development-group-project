package src;
import java.util.regex.Pattern;

public class Booking {
    private String date; // Format: "2025-03-13"
    private String time; // Format: "16:00:00"
    private String endTime;
    private int roomNo;
    private Patient patientForBooking;
    private Doctor doctorForBooking;
    private final String dateFormat = "^\\d{4}-\\d{2}-\\d{2}$";
    private final String timeFormat = "^\\d{2}:\\d{2}:\\d{2}$";

    // Constructor
    public Booking(String date, String time, String endTime, int roomNo, Patient patientForBooking, Doctor doctorForBooking) {

        if(!Pattern.matches(dateFormat,date)){
            throw new IllegalArgumentException("Invalid date format");
        }
        if(!Pattern.matches(timeFormat,endTime)){
            throw new IllegalArgumentException("Invalid time format");
        }
        if(!Pattern.matches(timeFormat,time)){
            throw new IllegalArgumentException("Invalid time format");
        }

        this.date = date;
        this.time = time;
        this.endTime = endTime;
        this.roomNo = roomNo;
        this.patientForBooking = patientForBooking;
        this.doctorForBooking = doctorForBooking;
    }

    public String[] toArray() {
	    return new String[] {
	        this.getDate(),
	        this.getTime(),
	        this.getEndTime(),
	        Integer.toString(this.getRoomNo()),
	        String.format("%s %s", this.getPatientForBooking().getFirstName(), this.getPatientForBooking().getLastName()),
	        String.format("%s %s", this.getDoctorForBooking().getFirstName(), this.getDoctorForBooking().getLastName())
	    };
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getEndTime() {return endTime;}

    public void setEndTime(String endTime) {this.endTime = endTime;}

    public int getRoomNo() {
        return roomNo;
    }

    public void setRoomNo(int roomNo) {
        this.roomNo = roomNo;
    }

    public Patient getPatientForBooking() {
        return patientForBooking;
    }

    public void setPatientForBooking(Patient patientForBooking) {
        this.patientForBooking = patientForBooking;
    }

    public Doctor getDoctorForBooking() {
        return doctorForBooking;
    }

    public void setDoctorForBooking(Doctor doctorForBooking) {
        this.doctorForBooking = doctorForBooking;
    }
    /**
     * This method removes the booking from the database from the side of the booking
     * @param db the database to remove the booking from
     * @author Joseph Ayling
     */
    public void removeBooking(Database db){
        db.removeBooking(this);
    }

    /**
     * This method changes the time and/or date a booking is for, and calls for that to be updated in the database
     * @param db the database where the doctor will be fetched from
     * @param newDate the new date to change the booking to
     * @param newTime the new start time to change the booking to
     * @param newEndTime the new end time to change the booking to
     * @author Joseph Ayling
     */
    public void rescheduleBooking(Database db, String newDate, String newTime, String newEndTime){
        if(!Pattern.matches(dateFormat,newDate)){
            throw new IllegalArgumentException("Invalid date format");
        }
        if(!Pattern.matches(timeFormat,newEndTime)){
            throw new IllegalArgumentException("Invalid time format");
        }
        if(!Pattern.matches(timeFormat,newTime)){
            throw new IllegalArgumentException("Invalid time format");
        }

        db.rescheduleBooking(this, new Booking(newDate, newTime, newEndTime, this.roomNo, this.patientForBooking, this.doctorForBooking));



    }
}
