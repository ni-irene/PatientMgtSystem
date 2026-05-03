#  Patient Management System

##  1. Project Title

**Patient Management System**

---

##  2. Project Description

The Patient Management System is a desktop-based application developed using Java and JavaFX.
It is designed to assist healthcare facilities in managing patient records, doctor information, and appointment scheduling efficiently.

The system provides a structured way to store, retrieve, and manage data using file-based storage (CSV files), ensuring simplicity and ease of use without requiring a database.

---

##  3. Objectives

* To design and implement a functional healthcare management system
* To apply Object-Oriented Programming (OOP) principles
* To demonstrate file handling and data persistence
* To build a graphical user interface using JavaFX
* To ensure modular and maintainable code structure

---

##  4. System Features

* Patient registration and management
* Doctor registration and management
* Appointment scheduling
* Data storage using CSV files
* Exception handling for system reliability
* Interactive graphical user interface

---

##  5. System Architecture

The system follows a modular structure:

* **Backend Layer**

  * Handles business logic and data processing
* **UI Layer**

  * Manages user interaction using JavaFX
* **Utility Layer**

  * Provides helper functions and logging

This separation improves maintainability and scalability.

---

##  6. Relationships in the System

* **One-to-Many**

  * One doctor can have many appointments
  * One patient can have many appointments

* **Many-to-One**

  * Many appointments belong to one doctor
  * Many appointments belong to one patient

---

##  7. Technologies Used

* Java
* JavaFX
* Maven
* File Handling (CSV)

---

##  8. Project Structure

```id="zcs8ap"
src/
 ├── backend/     # Models, managers, repositories
 ├── ui/          # JavaFX controllers
 └── util/        # Utility classes

resources/        # FXML files
patients.csv
doctors.csv
appointments.csv
pom.xml

---

##  9. Key Concepts Applied

* Object-Oriented Programming (Encapsulation, Inheritance, Polymorphism)
* Exception Handling
* File Handling
* MVC Design Pattern (inspired structure)


---

##  10. Conclusion

This project demonstrates the practical application of Java programming concepts in solving real-world problems.
It provides a solid foundation for building more advanced healthcare management systems.
