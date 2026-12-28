# Parcel Depot Manager

A Java Swing desktop application that simulates a parcel depot management system. The application allows depot staff to manage parcels, process customer collections, maintain a customer queue and generate end-of-day reports.

## Features

- **Process Customers:** Process the next customer in the queue and calculate the parcel collection fee.
- **Manage Queue:** Add customers to the waiting queue and manage collection requests.
- **Parcel Management:** Add new parcels and look up existing parcels.
- **Parcel Tracking:** View uncollected parcels and their current status.
- **End-of-Day Reports:** Generate `end_of_day_report.txt` and `depot_log.txt` containing collection records, fees and depot activity.
- **Graphical User Interface:** Interactive desktop interface built using Java Swing.

## Technologies Used

- Java 17+
- Java Swing (GUI)
- JUnit 5 (Automated Testing)
- Java Collections Framework
- File Handling and Exception Handling

## Requirements

- Java Development Kit (JDK) 17 or later.
- IntelliJ IDEA or Eclipse IDE.
- No external build tools or frameworks required.

## Getting Started

### Run in IntelliJ IDEA

1. Open the project folder in IntelliJ IDEA.
2. Ensure JDK 17 or later is configured.
3. Locate `src/app/DepotManagerApp.java`.
4. Run `DepotManagerApp`.

### Run from the Terminal

From the project root directory:

```bash
javac -encoding UTF-8 -d out -sourcepath src src/app/DepotManagerApp.java
```

Then launch the application:

```bash
java -cp out app.DepotManagerApp
```

## Project Structure

```text
ParcelDepotManager/
│
├── src/
│   ├── app/
│   │   └── DepotManagerApp.java
│   │
│   ├── controller/
│   │   └── DepotController.java
│   │
│   ├── model/
│   │   ├── Parcel.java
│   │   ├── Customer.java
│   │   ├── ParcelMap.java
│   │   ├── CustomerQueue.java
│   │   ├── Log.java
│   │   ├── ProcessingResult.java
│   │   ├── Worker.java
│   │   └── InvalidParcelDataException.java
│   │
│   ├── util/
│   │   ├── DataLoader.java
│   │   └── ReportWriter.java
│   │
│   └── view/
│       ├── DepotManagerFrame.java
│       ├── ParcelListPanel.java
│       ├── CustomerQueuePanel.java
│       ├── ProcessingPanel.java
│       └── ControlPanel.java
│
├── test/
│   ├── model/
│   ├── controller/
│   └── util/
│
├── data/
│   ├── parcels.txt
│   └── customers.txt
│
├── lib/
├── .gitignore
└── README.md
```

## Parcel Collection Fee

The application calculates collection fees using the following formula:

**Fee = (Weight × 0.5) + (Volume × 0.1) + (Days in Depot × 0.2)**

Where:

- Volume = Length × Width × Height.
- Parcels with IDs starting with `X` receive a 10% discount.
- All final fees are rounded to two decimal places.

## Design Patterns and Architecture

The application follows a three-tier architecture:

- **Model:** Man
