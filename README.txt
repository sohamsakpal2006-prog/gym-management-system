GYM MANAGEMENT SYSTEM
Core Java + HTML/CSS/JavaScript + MySQL

PROJECT OVERVIEW
This is a small web-based gym management application. HTML, CSS and JavaScript
provide the user interface. A Java HTTP server handles requests, and JDBC
connects the application to a MySQL database.

TECHNOLOGIES
- Java 17
- HTML, CSS and JavaScript
- MySQL
- JDBC (MySQL Connector/J)
- Maven

FEATURES
- Dashboard with member and trainer totals
- Member records: add, view, search, update and delete
- Trainer records: add, view, search, update and delete
- MySQL database storage using JDBC and PreparedStatement
- Export member records to a CSV backup file
- CSV backup runs in a separate Java thread
- Basic input validation and error messages

CORE JAVA CONCEPTS USED
- OOP: Person, Member and Trainer classes
- Abstraction: Person is an abstract class
- Inheritance: Member and Trainer extend Person
- Method overriding: Member and Trainer override getDetails()
- Method overloading: MemberDAO has two addMember() methods
- Exception handling: GymException and try/catch blocks
- Packages: config, model, dao, service, server and exception
- Multithreading: BackupService extends Thread
- File handling: members-backup.csv is created using Java file I/O
- JDBC: Connection, PreparedStatement and ResultSet

ONE-CLICK RUN (WINDOWS)
1. Make sure MySQL Server is running and the existing gym_management_new
   database contains the members and trainers tables.
2. Double-click RUN.bat.
3. Enter your MySQL password when asked. If the root password is blank, press
   Enter without typing anything.
4. The launcher compiles and starts the Java server, then opens Chrome at
   http://localhost:8080 automatically. Keep the launcher window open.

The launcher uses JDK 17 and Maven from the normal Windows installation paths.
It does not save your MySQL password. The first run may take longer while Maven
checks or downloads the MySQL JDBC dependency.

DATABASE NOTE
The app connects to gym_management_new on localhost:3306 by default. The
project includes database/gym_management.sql for a fresh database setup. Do
not run it over an existing database unless you have backed up your data.


PROJECT EXPLANATION
The browser sends requests to the Java server. The Java DAO classes run SQL
queries through JDBC. MySQL stores the member and trainer records. The backup
feature reads member records from MySQL and writes them to a CSV file on a
separate thread.

Before submitting, run the application on your own computer and make sure you
can explain the classes and features to your teacher.
