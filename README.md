# car rental Management System

This is an car rental Management System built in the form of a GUI desktop application developed in ***Java*** using ***MySQL*** as its database.
The GUI was designed using **Swing** and the database connectivity was managed using **JDBC API**.


This application can be used by any small to mid-sized companys to easily maintain and manage a car rental of all their-
- Cars 
- Customers 
- Suppliers
- Users 
- Transactions


## Features of the Application

- Users can manage car rental and stock of all the cars available in their company.
- Users can manage all rents and purchase transactions made by the company.
-Users can Book all rentals and purchase transactions made by the company.
- Supports three user types:
  1. Administrator
  2. Employee
  3. Customer
  


## How to Run the software

#### Minimum Requirements: JDK or JRE version 16.


1. You can find the Database sql in  the [SQL dump file](SQL/carrental.sql)

2. After the carrental schema has been locally created, you can go ahead and run the JAR file (carrental.jar) included in the zip folder.
3. Default credentials for the connection to MySQL database is:
    - Username: root
    - Password: 
    - port:3307
  
   
4. Once these credentials match, the JAR file should execute without any issues provided that you have the minimum JRE.
5. You can log into the application using Username: `root` and Password: `root`.
   [`dlist`](CarRental.jar)
### Note:

All the project dependencies are available in the [`lib`](lib/) directory.

***


## Source Code

The software code has been divided into four different packages:
  - Data Access Object (DAO): Contains the data access layer of the software that interacts directly with the database and its tables. Used for retrieval and modification of data.
  - Data Transfer Object (DTO): Contains the data transfer layer that allows the data to be transferred between the data access layer and the UI layer.
  - Database: Contains the ConnectionFactory class that retrieves the database connection and verifies user credentials for the application.
  - User Interface (UI): Contains all the GUI classes making up the interface layer of the software.

[here](src/com/carrental/) to skip directly to the source code.

