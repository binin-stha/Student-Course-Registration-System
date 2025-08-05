package com.studentapplication.controller;

import com.studentapplication.model.Course;
import com.studentapplication.model.Student;
import com.studentapplication.util.DataStorage;
import com.studentapplication.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AdminController {

    @FXML
    private TextField courseCodeField;

    @FXML
    private TextField courseNameField;

    @FXML
    private TextArea courseDescriptionArea;

    @FXML
    private TextField courseCapacityField;

    @FXML
    private TableView<Course> coursesTable;

    @FXML
    private TableColumn<Course, String> codeColumn;

    @FXML
    private TableColumn<Course, String> nameColumn;

    @FXML
    private TableColumn<Course, String> descriptionColumn;

    @FXML
    private TableColumn<Course, Integer> capacityColumn;

    @FXML
    private TableColumn<Course, Integer> enrolledColumn;

    @FXML
    private TextField studentUsernameField;

    @FXML
    private TextField studentPasswordField;

    @FXML
    private TextField studentIdField;

    @FXML
    private TextField studentNameField;

    @FXML
    private TextField studentEmailField;

    @FXML
    private TextField studentProgramField;

    @FXML
    private TextField studentSemesterField;

    @FXML
    private TableView<Student> studentsTable;

    @FXML
    private TableColumn<Student, String> studentUsernameColumn;

    @FXML
    private TableColumn<Student, String> studentIdColumn;

    @FXML
    private TableColumn<Student, String> studentNameColumn;

    @FXML
    private TableColumn<Student, String> studentEmailColumn;

    @FXML
    private TableColumn<Student, String> studentProgramColumn;

    @FXML
    private TableColumn<Student, String> studentSemesterColumn;

    private ObservableList<Course> courseList;
    private ObservableList<Student> studentList;

    @FXML
    public void initialize() {
        // Initialize course table
        codeColumn.setCellValueFactory(new PropertyValueFactory<>("code"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        capacityColumn.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        enrolledColumn.setCellValueFactory(new PropertyValueFactory<>("enrolledStudents"));

        // Initialize student table
        studentUsernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        studentIdColumn.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        studentNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        studentEmailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        studentProgramColumn.setCellValueFactory(new PropertyValueFactory<>("program"));
        studentSemesterColumn.setCellValueFactory(new PropertyValueFactory<>("semester"));

        loadCourses();
        loadStudents();
    }

    private void loadCourses() {
        List<Course> courses = DataStorage.getCourses();
        courseList = FXCollections.observableArrayList(courses);
        coursesTable.setItems(courseList);
    }

    private void loadStudents() {
        List<Student> students = DataStorage.getStudents();
        studentList = FXCollections.observableArrayList(students);
        studentsTable.setItems(studentList);
    }

    @FXML
    private void handleAddCourseAction(ActionEvent event) {
        String code = courseCodeField.getText();
        String name = courseNameField.getText();
        String description = courseDescriptionArea.getText();
        String capacityStr = courseCapacityField.getText();

        if (code.isEmpty() || name.isEmpty() || description.isEmpty() || capacityStr.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Error", "Please fill in all fields");
            return;
        }

        try {
            int capacity = Integer.parseInt(capacityStr);
            Course course = new Course(code, name, description, capacity);
            DataStorage.saveCourse(course);
            courseList.add(course);

            // Clear fields
            courseCodeField.clear();
            courseNameField.clear();
            courseDescriptionArea.clear();
            courseCapacityField.clear();

            showAlert(Alert.AlertType.INFORMATION, "Success", "Course added successfully");
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Capacity must be a number");
        }
    }

    @FXML
    private void handleDeleteCourseAction(ActionEvent event) {
        Course selectedCourse = coursesTable.getSelectionModel().getSelectedItem();
        if (selectedCourse != null) {
            DataStorage.deleteCourse(selectedCourse.getCode());
            courseList.remove(selectedCourse);
            showAlert(Alert.AlertType.INFORMATION, "Success", "Course deleted successfully");
        } else {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please select a course to delete");
        }
    }

    @FXML
    private void handleAddStudentAction(ActionEvent event) {
        String username = studentUsernameField.getText();
        String password = studentPasswordField.getText();
        String studentId = studentIdField.getText();
        String name = studentNameField.getText();
        String email = studentEmailField.getText();
        String program = studentProgramField.getText();
        String semester = studentSemesterField.getText();

        if (username.isEmpty() || password.isEmpty() || studentId.isEmpty() || name.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Error", "Please fill in all required fields (Username, Password, Student ID, Name)");
            return;
        }

        // Check if username already exists
        if (DataStorage.getUsers().stream().anyMatch(u -> u.getUsername().equals(username))) {
            showAlert(Alert.AlertType.ERROR, "Error", "Username already exists");
            return;
        }

        // Create student user (only students can be created by admin)
        Student student = new Student(username, password, studentId, name, email, program, semester);
        DataStorage.saveUser(student); // Save as user
        DataStorage.saveStudent(student); // Save as student

        studentList.add(student);

        // Clear fields
        studentUsernameField.clear();
        studentPasswordField.clear();
        studentIdField.clear();
        studentNameField.clear();
        studentEmailField.clear();
        studentProgramField.clear();
        studentSemesterField.clear();

        showAlert(Alert.AlertType.INFORMATION, "Success", "Student registered successfully");
    }

    @FXML
    private void handleDeleteStudentAction(ActionEvent event) {
        Student selectedStudent = studentsTable.getSelectionModel().getSelectedItem();
        if (selectedStudent != null) {
            // Remove from users
            List<com.studentapplication.model.User> users = DataStorage.getUsers();
            users.removeIf(u -> u.getUsername().equals(selectedStudent.getUsername()));
            
            // Rewrite users file
            try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter("data/users.txt"))) {
                for (com.studentapplication.model.User u : users) {
                    writer.println(u.getUsername() + "," + u.getPassword() + "," + u.getRole());
                }
            } catch (IOException e) {
                e.printStackTrace();
            }

            // Remove from students
            List<Student> students = DataStorage.getStudents();
            students.removeIf(s -> s.getUsername().equals(selectedStudent.getUsername()));
            
            // Rewrite students file
            try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter("data/students.txt"))) {
                for (Student s : students) {
                    writer.print(s.getUsername() + "," + s.getPassword() + "," + s.getStudentId() + "," + s.getName() + "," + (s.getEmail() != null ? s.getEmail() : "") + "," + (s.getProgram() != null ? s.getProgram() : "") + "," + (s.getSemester() != null ? s.getSemester() : ""));
                    for (String course : s.getRegisteredCourses()) {
                        writer.print("," + course);
                    }
                    writer.println();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }

            studentList.remove(selectedStudent);
            showAlert(Alert.AlertType.INFORMATION, "Success", "Student deleted successfully");
        } else {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please select a student to delete");
        }
    }

    @FXML
    private void handleLogoutAction(ActionEvent event) {
        SessionManager.getInstance().clearSession();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/studentapplication/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("Student Course Registration System");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}