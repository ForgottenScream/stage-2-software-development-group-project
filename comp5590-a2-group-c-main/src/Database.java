package src;

import java.sql.*;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.text.SimpleDateFormat;
import java.util.Set;
import java.io.*;

/**
 * This class defines all the database methods that are used to manipulate data to and from the interface.
 * @author James Hawes
 */
public class Database {
	private final static String dbType = "mysql"; // Change this value if using a different database

	/**
	 * The main method of the Database class which creates a database and tests the methods of this class.
	 * @param args Main method parameter using the methods.
	 * @author jh2258
	 */
	public static void main(String[] args) {
		Database db = new Database();
		db.testConnection();
		db.setUpDB();
		ArrayList<Booking> bookings = db.viewAllBookingsDate(3,2025);
		for (Booking booking : bookings) {
			System.out.println(booking.getDate());
		}
	}

	// CONNECTION AND INITIALISATION

	//Sets up the driver for mysql or mariadb, some member's couldn't set up mysql
	static {
		try {
			if (dbType.equals("mysql")) {
				Class.forName("com.mysql.cj.jdbc.Driver");
			}
			else if (dbType.equals("mariadb")) {
				Class.forName("org.mariadb.jdbc.Driver");
			}
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		}
	}

	/**
	 * This method establishes the connection to the database.
	 * @throws SQLException Error handling if connection fails.
	 * @author jh2258
	 */
	private Connection getConnection() throws SQLException {
		String url;
		if (dbType.equals("mysql")) {
			url = "jdbc:mysql://localhost/ReceptionDB?user=root&password=databasePassword";
		}
		else if (dbType.equals("mariadb")) {
			url = "jdbc:mariadb://localhost/ReceptionDB?user=root&password=databasePassword";
		} else {
			throw new IllegalArgumentException ("Unsupported database type: " + dbType);
		}
		return DriverManager.getConnection(url);
	}

	/**
	 * This method tests the connection to the database
	 * @author jh2258
	 */
	private void testConnection() {
		String query = "SELECT * FROM User";
		try (Connection connection = getConnection();
			 Statement statement = connection.createStatement();
			 ResultSet resultSet = statement.executeQuery(query)) {

			while (resultSet.next()) {
				System.out.println(resultSet.getString("user_id") + " - " +
						resultSet.getString("username") + " - " +
						resultSet.getString("password"));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	/**
	 * @author jh2258
	 * Function to reset the database
	 */
	public void setUpDB (){
		executeSQLFile();
	}
	/**
	 * @author jh2258
	 * Function that runs a sql script
	 */
	private void executeSQLFile(){
		File file = new File("src/dbSetupScript.sql");
		if (!file.exists()) {
			System.err.println("SQL file not found: " + file.getAbsolutePath());
			return;
		}
		try (Connection connection = getConnection()) {
			try (BufferedReader reader = new BufferedReader(new FileReader(file));
				 Statement stmt = connection.createStatement()) {
				StringBuilder sqlStatement = new StringBuilder();
				String line;
				while ((line = reader.readLine()) != null) {
					if (line.trim().isEmpty() || line.startsWith("--") || line.startsWith("#")) {
						continue;
					}
					sqlStatement.append(line).append(" ");
					if (line.trim().endsWith(";")) {
						stmt.execute(sqlStatement.toString());
						sqlStatement.setLength(0);
					}
				}
			}catch (IOException | SQLException e) {
				System.err.println("Error executing SQL file: " + e.getMessage());
				e.printStackTrace();
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}


	/**
	 * @param functionUsed, the name of the function being used to log
	 * @param currentUser, the current user's username
	 * @author jh2258
	 * Function to log user activity in the database
	 */
	public void logFunction (String functionUsed, String currentUser) {
		String query = "INSERT INTO Log(function_used,time_used,date_used,user_id) VALUES (?,?,?,?)";
		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {

			ps.setString(1, functionUsed);

			Time time = new Time(System.currentTimeMillis());
			Date date = new Date(System.currentTimeMillis());

			ps.setTime(2, time);
			ps.setDate(3, date);

			int currentUserID = this.getIdOfUser(currentUser);
			ps.setInt(4, currentUserID);

			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	// USER AUTHENTICATION AND ROLE MANAGEMENT

	/**
	 * @param username, the username to get the password for
	 * @return a string of the password for the user if it exists, if not return empty string
	 * @author jh2258
	 * Function to get the password of a specific user in the database
	 */
	public String getPasswordFromUser (String username) {
		String query = "SELECT password FROM User WHERE username = ?";
		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {

			ps.setString(1, username);

			try (ResultSet resultSet = ps.executeQuery()) {
				if (resultSet.next()) {
					return resultSet.getString("password");
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return "";
	}
	/**
	 * @param username, the username of the user logging in
	 * @return true of false if they are an admin or not
	 * @author jh2258
	 * Function to check if the user is an admin
	 */
	public boolean checkIfAdmin (String username) {
		String query = "SELECT * FROM Admin WHERE user_id = ?";

		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {
			int idToCheck = this.getIdOfUser(username);
			ps.setInt(1, idToCheck);

			try (ResultSet resultSet = ps.executeQuery()) {
				return resultSet.next();
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return false;
	}

	/**
	 * @param role, the role to check if its already in the database as a user
	 * @return true or false depending on if the role exists
	 * @author jh2258
	 * Helper function to ensure no duplicate users
	 */
	private boolean checkIfRoleBeenAdded (Role role) {
		Set<String> addedPhoneNumbers = new HashSet<>();

		String query = "SELECT p.phone_number FROM Patient p JOIN User u ON p.user_id = u.user_id " +
				"UNION SELECT d.phone_number FROM Doctor d  JOIN User u ON d.user_id = u.user_id " +
				"UNION SELECT a.phone_number FROM Admin a JOIN User u ON a.user_id = a.user_ID";
		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query);
			 ResultSet resultSet = ps.executeQuery()) {
			while (resultSet.next()) {
				addedPhoneNumbers.add(resultSet.getString("phone_number"));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return addedPhoneNumbers.contains(role.getPhoneNumber());
	}

	/**
	 * @param username, the username to get the id for
	 * @return an integer of the id for the user if it exists, if not return 0
	 * @author jh2258
	 * Function to get the id of a specific user in the database
	 */
	private int getIdOfUser (String username) {
		String query = "SELECT user_id FROM User WHERE username = ?";
		int userID = 0;

		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setString(1, username);
			try (ResultSet resultSet = ps.executeQuery()) {
				if (resultSet.next()) {
					userID = resultSet.getInt("user_id");
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return userID;
	}

	/**
	 * @param doctorToGetUsername, the doctor to get username of from user table
	 * @return Doctor to find username of
	 * @author jh2258
	 * Function to get the username of a doctor from the user table
	 */
	private String getUsernameFromDoctor (Doctor doctorToGetUsername) {
		String query = "SELECT username FROM User u JOIN Doctor d ON d.user_id = u.user_id " +
				"WHERE d.firstname = ? AND d.lastname = ? " +
				"AND d.phone_number = ? AND d.background = ?";

		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setString(1, doctorToGetUsername.getFirstName());
			ps.setString(2, doctorToGetUsername.getLastName());
			ps.setString(3, doctorToGetUsername.getPhoneNumber());
			ps.setString(4, doctorToGetUsername.getBackground());

			try (ResultSet resultSet = ps.executeQuery()) {
				if (resultSet.next()) {
					return resultSet.getString("username");
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return "";
	}

	/**
	 * @param patientToGetUsername, the patient to get username of from user table
	 * @return Patient to find username of
	 * @author jh2258
	 * Function to get the username of a patient from the user table
	 */
	private String getUsernameFromPatient (Patient patientToGetUsername) {
		String query = "SELECT username FROM User u JOIN Patient p ON p.user_id = u.user_id " +
				"WHERE p.firstname = ? AND p.lastname = ? AND p.phone_number = ? AND p.date_of_birth = ?";
		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setString(1, patientToGetUsername.getFirstName());
			ps.setString(2, patientToGetUsername.getLastName());
			ps.setString(3, patientToGetUsername.getPhoneNumber());
			ps.setDate(4, java.sql.Date.valueOf(patientToGetUsername.getDateOfBirth()));

			try (ResultSet resultSet = ps.executeQuery()) {
				if (resultSet.next()) {
					return resultSet.getString("username");
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return "";
	}

	// USER MANAGEMENT

	/**
	 * @param role, the user to make a username and password for and add to database
	 * @return a string of the username to be used to search for the new id generated
	 * @author jh2258
	 * Function to add a user to the database
	 */
	private String addUser(Role role) {
		String username = null;
		if (!this.checkIfRoleBeenAdded(role)) {
			Random rand = new Random();
			username = generateUsername(role, rand);
			String password = generatePassword(rand);

			String query = "INSERT INTO User (username, password) VALUES (?, ?)";

			try (Connection connection = getConnection();
				 PreparedStatement ps = connection.prepareStatement(query)) {
				ps.setString(1, username);
				ps.setString(2, password);
				ps.executeUpdate();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return username;
	}

	/**
	 * Helper function for generating usernames.
	 * @param role This is the role of the user to be created
	 * @param rand This is a random object that will generate random characters.
	 * @return The new username for the role.
	 */
	private String generateUsername(Role role, Random rand) {
		return role.getFirstName().substring(0, 2) + (rand.nextInt(90) + 10) +
				role.getPhoneNumber().substring(role.getPhoneNumber().length()-3);
	}

	/**
	 * Helper function for generating passwords.
	 * @param rand Takes the Random object in order to generate random characters.
	 * @return New password for the user.
	 */
	private String generatePassword(Random rand) {
		String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
		String other = "1234567890!@#$%^&*()";
		StringBuilder password = new StringBuilder();

		for (int i = 0; i < 8; i++) {
			if (i < 5) {
				password.append(alphabet.charAt(rand.nextInt(alphabet.length())));
			} else {
				password.append(other.charAt(rand.nextInt(other.length())));
			}
		}
		return password.toString();
	}

	/**
	 * @param doctor, the doctor to add to the database
	 * @author jh2258
	 * Function to add a doctor to the database
	 */
	public void addDoctor (Doctor doctor) {
		String username = this.addUser(doctor);

		String query = "INSERT INTO Doctor (firstname, lastname, phone_number, background, user_id) VALUES (?,?,?,?,?)";

		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {
			int currentUserId = this.getIdOfUser(username);
			ps.setString(1, doctor.getFirstName());
			ps.setString(2, doctor.getLastName());
			ps.setString(3, doctor.getPhoneNumber());
			ps.setString(4, doctor.getBackground());
			ps.setInt(5, currentUserId);

			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	/**
	 * @param DoctorToGetId, the doctor to get ID of from Doctor table
	 * @return Doctor to find ID of
	 * @author jh2258
	 * Function to get the ID of a doctor from the Doctor table
	 */
	private int getDoctorId (Doctor DoctorToGetId) {
		int doctorID = 0;
		String query = "SELECT doctor_id FROM Doctor WHERE firstname = ? AND lastname = ?" +
				"AND phone_number = ? AND background = ?";

		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setString(1, DoctorToGetId.getFirstName());
			ps.setString(2, DoctorToGetId.getLastName());
			ps.setString(3, DoctorToGetId.getPhoneNumber());
			ps.setString(4, DoctorToGetId.getBackground());

			try (ResultSet resultSet = ps.executeQuery()) {
				if (resultSet.next()){
					doctorID = resultSet.getInt("doctor_id");
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return doctorID;
	}

	/**
	 * @param PatientToGetID, the patient to get ID of from Patient table
	 * @return Patient to find ID of
	 * @author jh2258
	 * Function to get the ID of a patient from the Patient table
	 */
	private int getPatientId (Patient PatientToGetID) {
		int patientID = 0;
		String query = "SELECT patient_id FROM Patient WHERE firstname = ? AND lastname = ?" +
				"AND phone_number = ?";

		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setString(1, PatientToGetID.getFirstName());
			ps.setString(2, PatientToGetID.getLastName());
			ps.setString(3, PatientToGetID.getPhoneNumber());

			try (ResultSet resultSet = ps.executeQuery()) {
				if (resultSet.next()) {
					patientID = resultSet.getInt("patient_id");
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return patientID;
	}

	/**
	 * @return ArrayList of all the patients stored in the database
	 * @author jh2258
	 * Function to get all patients in the database
	 */
	public ArrayList<Patient> getAllPatients () {
		ArrayList<Patient> toReturn = new ArrayList<>();
		String query = "SELECT patient_id, firstname, lastname, phone_number, date_of_birth, gender, doctor_id FROM Patient";

		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {
			ResultSet resultSet = ps.executeQuery();
			while (resultSet.next()) {
				String firstname = resultSet.getString("firstname");
				String lastname = resultSet.getString("lastname");
				String phoneNumber = resultSet.getString("phone_number");
				String dateOfBirth = resultSet.getString("date_of_birth");
				Character gender = resultSet.getString("gender").charAt(0);
				Doctor doctor = this.getDoctorById(resultSet.getInt("doctor_id"));
				Patient toAdd = new Patient(firstname, lastname, phoneNumber, dateOfBirth, gender);
				toAdd.setAssignedDoctor(doctor);
				toReturn.add(toAdd);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return toReturn;
	}

	/**
	 * @param id, the id of the patient you want to make a patient object
	 * @return Patient object corresponding to inputted id
	 * @author jh2258
	 * Function retrieve a Patient object from a patient row in the database
	 */

	private Patient getPatientById (int id) {
		String query = "SELECT * FROM Patient WHERE patient_id = ?";
		Patient toReturn = null;
		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, id);
			ResultSet resultSet = ps.executeQuery();
			while (resultSet.next()) {
				String firstname = resultSet.getString("firstname");
				String lastname = resultSet.getString("lastname");
				String phoneNumber = resultSet.getString("phone_number");
				String dateOfBirth = resultSet.getString("date_of_birth");
				Character gender = resultSet.getString("gender").charAt(0);
				toReturn = new Patient(firstname, lastname, phoneNumber, dateOfBirth, gender);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return toReturn;
	}

	/**
	 * @return ArrayList of all the doctors stored in the database
	 * @author jh2258
	 * Function to get all doctors in the database
	 */
	public ArrayList<Doctor> getAllDoctors () {
		ArrayList<Doctor> toReturn = new ArrayList<>();
		String query = "SELECT * FROM Doctor";
		try (Connection connection = getConnection();
			 Statement statement = connection.createStatement();
			 ResultSet resultSet = statement.executeQuery(query)) {
			while (resultSet.next()) {
				String firstname = (resultSet.getString("firstname"));
				String lastname = (resultSet.getString("lastname"));
				String phoneNumber = (resultSet.getString("phone_number"));
				String background = (resultSet.getString("background"));
				Doctor toAdd = new Doctor(firstname,lastname,phoneNumber,background);
				toReturn.add(toAdd);
			}
		}catch (SQLException e) {
			e.printStackTrace();
		}
		return(toReturn);
	}
	/**
	 * @param doctorID, the id of the doctor you want to make a doctor object
	 * @return doctor object corresponding to inputted id
	 * @author jh2258
	 * Function to retrieve doctor object from a doctor row in the database
	 */
	private Doctor getDoctorById (int doctorID) {
		Doctor toReturn = null;
		String query = "SELECT * FROM Doctor WHERE doctor_id = ?";
		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, doctorID);

			try (ResultSet resultSet = ps.executeQuery()) {
				if (resultSet.next()) {
					String firstname = (resultSet.getString("firstname"));
					String lastname = (resultSet.getString("lastname"));
					String phoneNumber = (resultSet.getString("phone_number"));
					String background = (resultSet.getString("background"));
					toReturn = new Doctor(firstname,lastname,phoneNumber, background);
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return toReturn;
	}

	// PATIENT MANAGEMENT

	/**
	 * @param patientToAdd, the patient to add to the database
	 * @param doctorToAssign, the doctor to link with foreign key to patientToAdd
	 * @author jh2258
	 * Function to add a patient to the database
	 */
	public void enterNewPatient (Patient patientToAdd, Doctor doctorToAssign) {
		String username = this.addUser(patientToAdd);
		if (username == null) {
			System.err.println("Failed to create user for patient: " + patientToAdd.getFirstName() +
					" " + patientToAdd.getLastName());
			return;
		}
		String query = "INSERT INTO Patient (firstname, lastname, phone_number, date_of_birth, gender, " +
				"user_id, doctor_id) VALUES (?,?,?,?,?,?,?)";

		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {
			int currentUserId = this.getIdOfUser(username);
			int doctorId = this.getDoctorId(doctorToAssign);
			ps.setString(1, patientToAdd.getFirstName());
			ps.setString(2, patientToAdd.getLastName());
			ps.setString(3,patientToAdd.getPhoneNumber());
			ps.setDate(4,java.sql.Date.valueOf(patientToAdd.getDateOfBirth()));
			ps.setString(5, String.valueOf(patientToAdd.getGender()));
			ps.setInt(6,currentUserId);
			ps.setInt(7,doctorId);
			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	/**
	 * This method gets the Patients' doctor using the patient object.
	 * @param patientToFindDoctor This is the patient object that is needed to identify the doctor.
	 * @return The patients' doctor.
	 */
	public Doctor getPatientsDoctor(Patient patientToFindDoctor) {
		Doctor toReturn = null;
		int patient_id = this.getPatientId(patientToFindDoctor);
		if (patient_id <= 0) {
			System.err.println("Invalid patient ID for patient: " + patientToFindDoctor.getFirstName()
					+ " " + patientToFindDoctor.getLastName());
		}
		String query = "SELECT doctor_id FROM Patient WHERE patient_id = ?";
		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, patient_id);

			try (ResultSet resultSet = ps.executeQuery()) {
				if (resultSet.next()) {
					int doctorId = resultSet.getInt("doctor_id");
					toReturn = this.getDoctorById(doctorId);
				} else {
					System.err.println("No doctor found for patient ID: " + patient_id);
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return toReturn;
	}

	/**
	 * @param patientToChange, the patient to change the doctor of
	 * @param doctorToAssign the doctor to assign to the patient
	 * @author jh2258
	 * function to change the foreign key in db of the patients doctor to a new doctor
	 */
	public void changePatientsDoctor (Patient patientToChange, Doctor doctorToAssign) {
		int idOfPatient = this.getPatientId(patientToChange);
		int idOfDoctor = this.getDoctorId(doctorToAssign);

		String query = "UPDATE Patient SET doctor_id = ? WHERE patient_id = ?;";

		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, idOfDoctor);
			ps.setInt(2, idOfPatient);

			int rowsAffected = ps.executeUpdate();
			if (rowsAffected == 0) {
				System.err.println("No patient found with the given ID.");
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	// MESSAGE MANAGEMENT

	/**
	 * @param message, the message to send/store to/for the patient
	 * @param patientToSendMessageTo, the patient to send the message to
	 * @author jh2258
	 * Function to store a message for a patient in the database
	 */
	public boolean storePatientMessage(String message, Patient patientToSendMessageTo){
		int idToStore = this.getIdOfUser(this.getUsernameFromPatient(patientToSendMessageTo));

		if (idToStore <= 0) {
			System.err.println("Invalid patient ID. Message cannot be stored.");
			return false;
		}
		try {
			this.storeMessage(message, idToStore);
			return true;
		} catch (Exception e) {
			System.err.println("An error occurred while storing the message: " + e.getMessage());
			return false;
		}
	}

	/**
	 * @param message, the message to send/store to/for the doctor
	 * @param doctorToSendMessageTo, the doctor to send the message to
	 * @author jh2258
	 * Function to store a message for a doctor in the database
	 */
	public boolean storeDoctorMessage(String message, Doctor doctorToSendMessageTo){
		int idToStore = this.getIdOfUser(this.getUsernameFromDoctor(doctorToSendMessageTo));
		if (idToStore <= 0) {
			System.err.println("Invalid doctor ID for :" + doctorToSendMessageTo.getFirstName()
					+ " " + doctorToSendMessageTo.getLastName() + "\n " +"Message cannot be stored.");
			return false;
		}

		try {
			this.storeMessage(message, idToStore);
			return true;
		} catch (Exception e) {
			System.err.println("An error occurred while storing the message: " + e.getMessage());
			return false;
		}
	}

	/**
	 * @param message, the message to send/store to/for the user
	 * @param user_id, the user to send the message to
	 * @author jh2258
	 * Function to store a message for a user in the database, is helper function for doctor and patients versions of this function
	 */
	private void storeMessage(String message, int user_id){
		String query = "INSERT INTO Message (message, user_id) VALUES (?, ?)";
		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setString(1, message);
			ps.setInt(2,user_id);
			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	/**
	 * @param patientToGetMessagesFor, the patient to get the message for
	 * @return ArrayList<String>, an array list of type string each containing a message for that specific patient
	 * @author jh2258
	 * Function to retrieve messages for a specific patient
	 */
	public ArrayList<String> getPatientsMessages (Patient patientToGetMessagesFor){
		int user_id = this.getIdOfUser(this.getUsernameFromPatient(patientToGetMessagesFor));
		if (user_id <= 0) {
			System.err.println("Invalid patient ID: " + patientToGetMessagesFor.getFirstName() + " "
					+ patientToGetMessagesFor.getLastName() + "\n" + "Message cannot be stored.");
			return new ArrayList<>();
		}
		return (this.getMessages(user_id));
	}

	/**
	 * @param doctorToGetMessagesFor, the doctor to get the message for
	 * @return ArrayList<String>, an array list of type string each containing a message for that specific doctor
	 * @author jh2258
	 * Function to retrieve messages for a specific doctor
	 */
	public ArrayList<String> getDoctorsMessages (Doctor doctorToGetMessagesFor){
		int user_id = this.getIdOfUser(this.getUsernameFromDoctor(doctorToGetMessagesFor));
		if (user_id <= 0) {
			System.err.println("Invalid doctor ID: " + doctorToGetMessagesFor.getFirstName() + " " +
					doctorToGetMessagesFor.getLastName() + "\n" + "Message cannot be stored.");
			return new ArrayList<>();
		}
		return(this.getMessages(user_id));
	}

	/**
	 *
	 * @param username the username to get the users messages for
	 * @return array list of messages
	 * Function to get all the messages for a user
	 */
	public ArrayList<String> getUsersMessages (String username){
		int user_id = this.getIdOfUser(username);
		if (user_id <= 0) {
			System.err.println("Invalid username ID: ");
			return new ArrayList<>();
		}
		return(this.getMessages(user_id));
	}

	/**
	 * @param user_id, the user to get the messages for
	 * @return ArrayList<String>, an array list of type string each containing a message for that specific user
	 * @author jh2258
	 * Helper function to retrieve messages for a specific user, is employed by the doctor and patient version of this function
	 */
	private ArrayList<String> getMessages(int user_id){
		ArrayList<String> toReturn = new ArrayList<>();
		String query = "SELECT * FROM Message WHERE user_id = ?";
		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, user_id);
			try (ResultSet resultSet = ps.executeQuery()) {
				while (resultSet.next()) {
					toReturn.add(resultSet.getString("message"));
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return(toReturn);

	}


	// BOOKING MANAGEMENT
	/**
	 * @param bookingToAdd, the booking object to add to database
	 * @author jh2258
	 * Function to add a booking to the database
	 */
	public void addBooking (Booking bookingToAdd){
		int patientId = this.getPatientId(bookingToAdd.getPatientForBooking());
		int doctorId = this.getDoctorId(bookingToAdd.getDoctorForBooking());

		if (patientId <= 0 || doctorId <= 0) {
			System.err.println("Invalid patient ID or doctor ID. Booking not added.");
			return;
		}

		String query = "INSERT INTO Booking(date_of_booking,time_of_booking,end_of_booking," +
				"room_no,patient_id,doctor_id) VALUES (?,?,?,?,?,?)";

		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setDate(1,this.getDate(bookingToAdd.getDate()));
			ps.setTime(2,this.getTime(bookingToAdd.getTime()));
			ps.setTime(3,this.getTime(bookingToAdd.getEndTime()));
			ps.setInt(4,bookingToAdd.getRoomNo());
			ps.setInt(5,patientId);
			ps.setInt(6,doctorId);
			ps.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	/**
	 * @param doctorToSeeBookings, the doctor to view all the bookings for
	 * @return an array list of type Booking of all bookings for a specific doctor
	 * @author jh2258
	 * Function to get all the bookings of a specific doctor from the database
	 */
	public ArrayList<Booking> viewAllBookingsDoctor(Doctor doctorToSeeBookings){
		int doctor_id = this.getDoctorId(doctorToSeeBookings);
		ArrayList<Booking> toReturn = new ArrayList<>();
		String query = "SELECT * FROM Booking WHERE doctor_id = ?";
		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, doctor_id);
			try (ResultSet resultSet = ps.executeQuery()) {
				while (resultSet.next()) {
					String date = resultSet.getString("date_of_booking");
					String time = resultSet.getString("time_of_booking");
					String endTime = resultSet.getString("end_of_booking");
					int roomNo = resultSet.getInt("room_no");
					Patient patientOfBooking = this.getPatientById(resultSet.getInt("patient_id"));
					Doctor doctorOfBooking = this.getDoctorById(resultSet.getInt("doctor_id"));
					Booking toAdd = new Booking(date,time,endTime,roomNo,patientOfBooking,doctorOfBooking);
					toReturn.add(toAdd);
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return(toReturn);
	}
	/**
	 * @param patientToSeeBookings, the patient to view all the bookings for
	 * @return an array list of type Booking of all bookings for a specific patient
	 * @author jh2258
	 * Function to get all the bookings of a specific patient from the database
	 */
	public ArrayList<Booking> viewAllBookingsPatient(Patient patientToSeeBookings){
		int patient_id = this.getPatientId(patientToSeeBookings);
		ArrayList<Booking> toReturn = new ArrayList<>();
		String query = "SELECT * FROM Booking WHERE patient_id = ?";
		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, patient_id);
			try (ResultSet resultSet = ps.executeQuery()) {
				while (resultSet.next()) {
					String date = resultSet.getString("date_of_booking");
					String time = resultSet.getString("time_of_booking");
					String endTime = resultSet.getString("end_of_booking");
					int roomNo = resultSet.getInt("room_no");
					Patient patientOfBooking = this.getPatientById(resultSet.getInt("patient_id"));
					Doctor doctorBooking = this.getDoctorById(resultSet.getInt("doctor_id"));
					Booking toAdd = new Booking(date,time,endTime,roomNo,patientOfBooking,doctorBooking);
					toReturn.add(toAdd);
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return(toReturn);
	}
	/**
	 * @param month the month to see all the bookings on
	 * @param year the year to see all the bookings on
	 * @return an array list of type Booking of all bookings for a specific month and year
	 * @author jh2258
	 * Function to get all the bookings of a specific month and year from the database
	 */
	public ArrayList<Booking> viewAllBookingsDate(int month, int year){
		ArrayList<Booking> toReturn = new ArrayList<>();
		String query = "SELECT * FROM Booking WHERE MONTH(date_of_booking) = ? AND YEAR(date_of_booking) = ?";
		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setInt(1, month);
			ps.setInt(2, year);
			try (ResultSet resultSet = ps.executeQuery()) {
				while (resultSet.next()) {
					String date = resultSet.getString("date_of_booking");
					String time = resultSet.getString("time_of_booking");
					String endTime = resultSet.getString("end_of_booking");
					int roomNo = resultSet.getInt("room_no");
					Patient patientOfBooking = this.getPatientById(resultSet.getInt("patient_id"));
					Doctor doctorBooking = this.getDoctorById(resultSet.getInt("doctor_id"));
					Booking toAdd = new Booking(date,time,endTime,roomNo,patientOfBooking,doctorBooking);
					toReturn.add(toAdd);
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return(toReturn);
	}
	/**
	 * @return an array list of type Booking of all bookings
	 * @author jh2258
	 * Function to get all the bookings from the database
	 */
	public ArrayList<Booking> viewAllBookings(){
		ArrayList<Booking> toReturn = new ArrayList<>();
		String query = "SELECT * FROM Booking";
		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {
			try (ResultSet resultSet = ps.executeQuery()) {
				while (resultSet.next()) {
					String date = resultSet.getString("date_of_booking");
					String time = resultSet.getString("time_of_booking");
					String endTime = resultSet.getString("end_of_booking");
					int roomNo = resultSet.getInt("room_no");
					Patient patientOfBooking = this.getPatientById(resultSet.getInt("patient_id"));
					Doctor doctorBooking = this.getDoctorById(resultSet.getInt("doctor_id"));
					Booking toAdd = new Booking(date,time,endTime,roomNo,patientOfBooking,doctorBooking);
					toReturn.add(toAdd);
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return(toReturn);
	}

	/**
	 * @param booking the booking to be removed from the database
	 * @author jh2258
	 * Function to remove a booking from the database
	 */
	public void removeBooking(Booking booking){

		String query = "DELETE FROM Booking WHERE date_of_booking = ? AND time_of_booking =  ? AND patient_id = ?;";

		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)) {
			ps.setDate(1,this.getDate(booking.getDate()));
			ps.setTime(2, this.getTime(booking.getTime()));
			ps.setInt(3,this.getPatientId(booking.getPatientForBooking()));
			ps.execute();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	/**
	 * @param bookingToChange the booking to reschedule
	 * @param wantedBooking the new booking to be made
	 */
	public void rescheduleBooking(Booking bookingToChange, Booking wantedBooking){
		this.removeBooking(bookingToChange);
		this.addBooking(wantedBooking);
	}


	/**
	 * @param wantedBooking the booking to check if it can be made
	 * @return True - if the booking shouldn't be made, returns False if it can be made
	 * Function to check if a wanted booking overlaps with any current bookings
	 */
	public boolean checkForBookings(Booking wantedBooking){
		boolean overlapping = false;
		String query = "SELECT date_of_booking, time_of_booking FROM Booking " +
				" WHERE doctor_id = ? AND date_of_booking = ? AND ((? < end_of_booking AND ?> time_of_booking)" +
				"OR (? > time_of_booking AND ?< end_of_booking) OR (? < time_of_booking AND ? > end_of_booking)" +
				" OR (? = time_of_booking AND ? = end_of_booking))";
		try (Connection connection = getConnection();
			 PreparedStatement ps = connection.prepareStatement(query)){
			ps.setInt(1,this.getDoctorId(wantedBooking.getDoctorForBooking()));
			ps.setDate(2,this.getDate(wantedBooking.getDate()));
			ps.setTime(3,this.getTime(wantedBooking.getTime()));
			ps.setTime(4,this.getTime(wantedBooking.getTime()));
			ps.setTime(5,this.getTime(wantedBooking.getEndTime()));
			ps.setTime(6,this.getTime(wantedBooking.getEndTime()));
			ps.setTime(7,this.getTime(wantedBooking.getTime()));
			ps.setTime(8,this.getTime(wantedBooking.getEndTime()));
			ps.setTime(9,this.getTime(wantedBooking.getTime()));
			ps.setTime(10,this.getTime(wantedBooking.getEndTime()));

			try (ResultSet resultSet = ps.executeQuery()){
				overlapping = resultSet.next();
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return overlapping;
	}

	/**
	 * @param date the string date to be converted into a sql date
	 * @return the sql date of a string date
	 * Function to turn a String date into a SQL date
	 */

	private java.sql.Date getDate(String date){
		if (date == null || date.isEmpty()) {
			System.err.println("Provided date string is null or empty.");
			return null;
		}

		java.sql.Date dateToReturn = null;
		SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
		try {
			java.util.Date dateToConvert = formatter.parse(date);
			dateToReturn = new java.sql.Date(dateToConvert.getTime());
		} catch (ParseException e) {
			System.err.println("Error parsing date: " + e.getMessage());
		}
		return dateToReturn;
	}

	/**
	 * @param time the string time to be converted
	 * @return the SQL time of the string time
	 * Function to convert a String time into a SQL Time
	 */

	private Time getTime(String time){
		if (time == null || time.isEmpty()) {
			System.err.println("Provided time string is null or empty.");
			return null;
		}
		Time toReturn = null;
		SimpleDateFormat formatter = new SimpleDateFormat("HH:mm:ss");
		try{
			long milliSeconds = formatter.parse(time).getTime();
			toReturn = new Time(milliSeconds);
		} catch (ParseException e) {
			System.err.println("Error parsing time: " + e.getMessage());
		}
		return toReturn;
	}
}