# Student Application Management System

A modular desktop application for managing student information, built with Java, JavaFX, and Maven. This project demonstrates best practices in software architecture, modular programming, and user interface design.

## Features

- Add, update, and delete student records
- Search and filter student information
- Responsive and interactive JavaFX user interface
- Modular codebase with clear separation of concerns (MVC pattern)
- Easy to maintain and extend

## Technologies Used

- Java 17+
- JavaFX
- Maven
- Modular Programming (Java Modules)
- MVC Design Pattern

## Project Structure

- `com.studentapplication` - Main application module
- `com.studentapplication.controller` - Controllers for handling UI logic
- `com.studentapplication.model` - Data models representing student entities
- `com.studentapplication.util` - Utility classes

## Getting Started

### Prerequisites

- Java 17 or higher installed
- Maven installed

### Build Instructions

1. Clone the repository:
   ```sh
   git clone https://github.com/yourusername/StudentApplication.git
   cd StudentApplication
   ```

## Build the project using Maven:
mvn clean package
This will generate a JAR file in the out/artifacts/StudentApplication_jar directory.

## Running the JAR File
1. Navigate to the JAR file directory:
cd out/artifacts/StudentApplication_jar

2. Run the JAR file:
java --module-path "path\to\javafx-sdk\lib" --add-modules javafx.controls,javafx.fxml -jar StudentApplication.jar
Replace path\to\javafx-sdk\lib with the actual path to your JavaFX SDK lib folder.

## License
This project is licensed under the MIT License.

## Author
Binin Dhon Shrestha

