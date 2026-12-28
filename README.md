#Parcel Depot Manager

A Java Swing application that simulates customers collecting parcels from a depot.

Requirements

JDK 17 or later. No build tool is needed.

Run

In IntelliJ IDEA, open this folder, select DepotManagerApp and click Run.

From a terminal in this folder:

javac -encoding UTF-8 -d out -sourcepath src src/app/DepotManagerApp.java
java -cp out app.DepotManagerApp
Test

In IntelliJ IDEA, run All Tests. In Eclipse, right-click test and choose Run As > JUnit Test.

Features
Process the next customer and show the fee
Join the queue, add a parcel and look up a parcel
View uncollected parcels and the customer queue
End Day: saves end_of_day_report.txt and depot_log.txt
Structure
Folder	Contents
src/model	Data classes and fee calculation
src/controller	MVC controller and observer interface
src/view	Swing screens
src/util	File loading and report writing
src/app	Entry point
test	JUnit 5 tests
data	Sample parcels and customers
Fee

fee = weight x 0.5 + volume x 0.1 + days x 0.2, with 10% off parcel IDs starting with X, rounded to 2 decimal places.

Design patterns

Singleton (Log), MVC and Observer (DepotController.DepotListener).
