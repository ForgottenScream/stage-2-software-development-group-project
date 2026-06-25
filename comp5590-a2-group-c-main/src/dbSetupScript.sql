-- DROP DB if already exists

DROP DATABASE IF EXISTS `ReceptionDB`;

-- CREATE DB
CREATE DATABASE `ReceptionDB`;
USE `ReceptionDB`;



-- CREATE USER TABLE
CREATE TABLE User (
	user_id INT NOT null auto_increment,
    username VARCHAR(50) NOT Null,
    password VARCHAR(50),
    PRIMARY KEY (user_id),
    CONSTRAINT UNIQUE_USERNAME UNIQUE (username)
    );

-- CREATE DOCTOR TABLE
CREATE TABLE Doctor (
	doctor_id INT NOT null auto_increment,
    firstname VARCHAR(50),
    lastname VARCHAR(50),
	phone_number VARCHAR(20),
    background VARCHAR(30),
    user_id INT NOT NULL,
    PRIMARY KEY (doctor_id),
	FOREIGN KEY (user_id) references User(user_id),
    CONSTRAINT check_phone2 CHECK (phone_number not like '%[^0-9]%'),
	CONSTRAINT UNIQUE_PHONE_NUMBER UNIQUE (phone_number)
    );
    
-- CREATE PATIENT TABLE
CREATE TABLE Patient (
	patient_id INT NOT null auto_increment,
    firstname VARCHAR(50),
    lastname VARCHAR(50),
    phone_number VARCHAR (20),
    date_of_birth DATE,
    gender CHAR(1) CHECK ( gender IN ('F', 'M', 'O') ),
    user_id INT NOT null,
    doctor_id INT NOT null,
    PRIMARY KEY (patient_id),
    FOREIGN KEY (user_id) references User(user_id),
    FOREIGN KEY (doctor_id) references Doctor(doctor_id),
    CONSTRAINT check_phone CHECK (phone_number not like '%[^0-9]%'),
	CONSTRAINT UNIQUE_PHONE_NUMBER2 UNIQUE (phone_number)
    );
    

-- CREATE ADMIN TABLE
CREATE TABLE Admin (
	admin_id INT NOT null auto_increment,
    firstname VARCHAR(50),
    lastname VARCHAR(50),
	phone_number VARCHAR (20),
    level_of_access INT CHECK (level_of_access IN (1,2,3)),
    user_id INT NOT NULL,
    PRIMARY KEY (admin_id),
	FOREIGN KEY (user_id) references User(user_id),
	CONSTRAINT check_phone3Messages CHECK (phone_number not like '%[^0-9]%'),
	CONSTRAINT UNIQUE_PHONE_NUMBER3 UNIQUE (phone_number)
    );
    
-- CREATE BOOKING TABLE
CREATE TABLE Booking (
	date_of_booking DATE NOT NULL,
    time_of_booking TIME NOT NUll,
    end_of_booking TIME NOT NULL,
    room_no INT CHECK (room_no >0 AND room_no <11),
    patient_id INT NOT NULL,
    doctor_id INT NOT NULL,
    PRIMARY KEY (date_of_booking,time_of_booking,room_no),
	FOREIGN KEY (patient_id) references Patient(patient_id),
    FOREIGN KEY (doctor_id) references Doctor(doctor_id)
    );

-- CREATE TABLE MESSAGE
CREATE TABLE Message(
	message_id INT NOT null auto_increment,
    message VARCHAR(200),
    user_id INT NOT NULL,
    PRIMARY KEY (message_id),
    FOREIGN KEY (user_id) references User(user_id)
    );
    
-- INSERTING TEST DATA
INSERT INTO User (username,password)
VALUES
	('username','password'),
    ('testUserDoctor123','passwordDoctor123'),
    ('testUserPatient123','passwordPatient123');

INSERT INTO Doctor (firstname,lastname,phone_number,background,user_id)
VALUES
	('Finn','Dark','07832374523','Neuro-Seurgon',2);
    
INSERT INTO Patient (firstname,lastname,phone_number,date_of_birth,gender,user_id,doctor_id)
VALUES
	('Jimbob','Sewah','07654934401','2004-03-16','M',3,1);
    
INSERT INTO Admin (firstname,lastname,phone_number,level_of_access,user_id)
VALUES
	('Joe','Baker','07456283045',3,1);
        
INSERT INTO Booking (date_of_booking,time_of_booking,end_of_booking,room_no,patient_id,doctor_id)
VALUES
	('2025-03-23','16:00:00','17:00:00',5,1,1);
    
INSERT INTO Message (message,user_id)
VALUES
	('Welcome to the Admin interface', 1),
    ('Updated List of Doctors', 1),
    ('Doctor Sarah Bright has been removed from database due to retiring', 1),
    ('Reception System will be down from 00:00:00 to 04:00:00 on 2024-01-01 for an upadte', 1);


    
    