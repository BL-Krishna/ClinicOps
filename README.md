# ClinicOps

## Project Introduction & Scope
ClinicOps is a console-based application designed for **TownClinic** (a small healthcare facility) to replace their manual paper-based records. The application manages the entire lifecycle of a patient visit, from initial registration to appointment scheduling and booking completion.

---

## System Actors & User Stories

### A. Clinic Administrator (Super User)
*   **User Story 1:** As an Admin, I want to create and add details of doctors associated with TownClinic. Doctors' details include name, specialization, years of experience, and their availability shifts (Morning: 9.00 AM to 1.00 PM, Evening: 4.00 PM to 8.00 PM, or Both).
*   **User Story 2:** As an Admin, I can bulk-import doctor data and schedules from a file so that I don't have to enter them manually.
*   **User Story 5:** As an Admin, I want an audit log of all system errors and bookings to ensure the clinic data is secure and traceable.
*   **User Story 6:** As an Admin, I want to have Doctor and Patient Data as persistent.

### B. Front Desk Executive (Primary User)
*   **User Story 3:** As a Front Desk Executive, I want to register new patients with their contact details so that we have a digital record of everyone seeking care. Patients can walk in or call. Patient details include name, gender, age, specialization looking for.
*   **User Story 4:** As a Front Desk Executive, I want to see which doctors are available for a specific specialty (e.g., Cardiology) so I can book the appointment. Appointment slots are available every 30 minutes.

---

## Detailed Use Cases

### UC1: Console Based Menu
*   Goal: Create a console-based application with interactive menus for clinic personas.
*   Flow: Shows welcome message, asks for role (1. Admin, 2. Front Desk Executive, 3. Exit). Displays role-specific sub-menus with logout capability.

### UC2: Doctors' Data in the System
*   Goal: Admin registers up to 3 doctors' details in class-level variables and prints them.
*   Flow: Validates experience input as integer and checks for non-empty string fields.

### UC3: Refactored UC2 (Doctor Object & ArrayList)
*   Goal: Refactor doctor management by implementing a dedicated `Doctor` class and storing records dynamically.
*   Flow: Implements dynamic memory storing via `ArrayList`, generates unique padded IDs (e.g., D0001), and implements `toString()` for clean listing.

### UC4: Fixed Values for Shift and Specialisation (Enums)
*   Goal: Standardize shift and specialization fields to prevent formatting errors and typos.
*   Flow: Introduces `Specialization` and `Shift` enums. ScannerHelper updated to display lists of choices dynamically.

### UC5: Bulk Data Entry for Doctors
*   Goal: Read doctors' details from a `.csv` file.
*   Flow: Prompts for CSV file path, parses using BufferedReader, converts fields, validates against enums, and imports in bulk.

### UC6: Using OpenCSV Library (Optional)
*   Goal: Integrate OpenCSV for robust CSV parsing, individual row error logging, and duplicate checking.
*   Flow: Logs formatting/misspelling errors per record instead of failing the entire import. Performs uniqueness check (Name + Specialization + Experience).

### UC7: Register Patient Data
*   Goal: Front Desk Executive registers patient's basic details and validates mobile numbers.
*   Flow: Generates unique patient IDs (e.g., P0001) and validates Indian mobile numbers using regular expressions.

### UC8: Check Registration Status via Mobile Number
*   Goal: Prevent duplicate patient profiles by checking registration status prior to form entry.
*   Flow: Queries existing list using mobile number. If found, displays details and returns. Otherwise, prompts for details.

### UC9: Appointment Booking by System
*   Goal: Automatic appointment assignment based on doctor slot availability.
*   Flow: Offers 16 half-hour slots per doctor (Morning/Evening). Books first available matching slot or assigns at random if multiple doctors are free.

### UC10: Appointment Booking Considering Specialization
*   Goal: Match patients with doctors of the requested specialization.
*   Flow: Filters doctor list by Specialization and checks slot availability.

### UC11: Shift Aware Appointment Booking
*   Goal: Match patients with doctors based on specializations and compatible shifts.
*   Flow: Introduces shift availability checks to prevent morning-shift doctors from being scheduled in evening slots.

### UC12: The Logging Infrastructure
*   Goal: Create an internal audit logging utility (`AuditLogger`).
*   Flow: Implements audit logs for core activities. Admin Menu includes a "View Audit Logs" option.

### UC13: Functional Logging (Traceability)
*   Goal: Record key transactions (such as successful bookings and registrations) into the audit log.

### UC14: Error & Security Logging
*   Goal: Log input errors, validation failures, and repeated failed login/security attempts.

### UC15: Log4j Migration
*   Goal: Migrate custom logging implementation to Log4j for professional log-level management.

### UC16: Relational Persistence (MySQL/JDBC) (Optional)
*   Goal: Persist clinic data in a MySQL database using JDBC.

### UC17: ORM Persistence (Hibernate/JPA) (Optional)
*   Goal: Migrate relational mapping to Hibernate/JPA for clean database transactions.
