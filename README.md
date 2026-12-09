# StayEase – Hotel Reservation System

## About the Project
StayEase is a Java-based Hotel Reservation System developed using Java Swing. It provides a graphical interface to manage hotel rooms, reservations, customers, and payments.

## Features
- Dashboard with room and reservation summaries
- Room Management (Add, Edit, and Delete)
- Room Categorization (Standard, Deluxe, and Suite)
- Create and Cancel Reservations
- Customer Management
- Payment Management
- UPI QR Code Generation (Demo)
- Booking History
- Data Persistence using File Handling
## Project Highlights

- User-friendly graphical interface built using Java Swing.
- Automatic room availability updates based on reservations.
- Booking validation to prevent overlapping reservations.
- Persistent storage to retain booking data after restarting the application.
## Technologies Used
- Java
- Java Swing
- Object Serialization
- ZXing QR Code Library

## Payment Information
The UPI payment feature is provided for demonstration purposes. Payment confirmation is simulated, and actual financial transactions are not processed.

## How to Run

1. Download the project files.
2. Keep `HotelReservationSystem.java` and `core-3.5.3.jar` in the same folder.
3. Open PowerShell in that folder.
4. Compile the program:

```powershell
javac -cp ".;core-3.5.3.jar" HotelReservationSystem.java
```

5. Run the application:

```powershell
java -cp ".;core-3.5.3.jar" HotelReservationSystem
```

## Developer
Preethi R
