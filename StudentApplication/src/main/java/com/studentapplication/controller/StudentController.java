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

public class StudentController {

    @FXML
    private Label studentNameLabel;

    @FXML
    private Label studentIdLabel;

    @FXML
    private TextField usernameField;

    @FXML
    private TextField passwordField;

    @FXML
    private TextField profileStudentIdField;

    @FXML
    private TextField nameField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField programField;

    @FXML
    private TextField semesterField;

    @FXML
    private TableView<Course> availableCoursesTable;

    @FXML
    private TableColumn<Course, String> availableCodeColumn;

    @FXML
    private TableColumn<Course, String> availableNameColumn;

    @FXML
    private TableColumn<Course, String> availableDescriptionColumn;

    @FXML
    private TableColumn<Course, Integer> availableCapacityColumn;

    @FXML
    private TableColumn<Course, Integer> availableEnrolledColumn;

    @FXML
    private TableView<Course> registeredCoursesTable;

    @FXML
    private TableColumn<Course, String> registeredCodeColumn;

    @FXML
    private TableColumn<Course, String> registeredNameColumn;

    @FXML
    private TableColumn<Course, String> registeredDescriptionColumn;

    @FXML
    private TableColumn<Course, Integer> registeredCapacityColumn;

    @FXML
    private TableColumn<Course, Integer> registeredEnrolledColumn;

    private ObservableList<Course> availableCourseList;
    private ObservableList<Course> registeredCourseList;
    private Student currentStudent;

    @FXML
    public void initialize() {
        currentStudent = SessionManager.getInstance().getCurrentStudent();

        if (currentStudent != null) {
            studentNameLabel.setText(currentStudent.getName());
            studentIdLabel.setText(currentStudent.getStudentId());
            
            // Initialize profile fields
            loadProfileData();
        }

        // Initialize available courses table
        availableCodeColumn.setCellValueFactory(new PropertyValueFactory<>("code"));
        availableNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        availableDescriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        availableCapacityColumn.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        availableEnrolledColumn.setCellValueFactory(new PropertyValueFactory<>("enrolledStudents"));

        // Initialize registered courses table
        registeredCodeColumn.setCellValueFactory(new PropertyValueFactory<>("code"));
        registeredNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        registeredDescriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        registeredCapacityColumn.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        registeredEnrolledColumn.setCellValueFactory(new PropertyValueFactory<>("enrolledStudents"));

        // Load courses
        loadAvailableCourses();
        loadRegisteredCourses();
        
        // Set fields to read-only initially
        setProfileFieldsEditable(false);
    }

    private void loadProfileData() {
        usernameField.setText(currentStudent.getUsername());
        passwordField.setText(currentStudent.getPassword());
        profileStudentIdField.setText(currentStudent.getStudentId());
        nameField.setText(currentStudent.getName());
        
        // Load email, program, and semester if they exist
        emailField.setText(currentStudent.getEmail() != null ? currentStudent.getEmail() : "");
        programField.setText(currentStudent.getProgram() != null ? currentStudent.getProgram() : "");
        semesterField.setText(currentStudent.getSemester() != null ? currentStudent.getSemester() : "");
    }

    private void setProfileFieldsEditable(boolean editable) {
        usernameField.setEditable(editable);
        passwordField.setEditable(editable);
        profileStudentIdField.setEditable(editable);
        nameField.setEditable(editable);
        emailField.setEditable(editable);
        programField.setEditable(editable);
        semesterField.setEditable(editable);
    }

    @FXML
    private void handleEditProfileAction(ActionEvent event) {
        setProfileFieldsEditable(true);
    }

    @FXML
    private void handleSaveProfileAction(ActionEvent event) {
        // Update student information
        currentStudent.setUsername(usernameField.getText());
        currentStudent.setPassword(passwordField.getText());
        currentStudent.setStudentId(profileStudentIdField.getText());
        currentStudent.setName(nameField.getText());
        currentStudent.setEmail(emailField.getText());
        currentStudent.setProgram(programField.getText());
        currentStudent.setSemester(semesterField.getText());
        
        // Save student data
        DataStorage.saveStudent(currentStudent);
        
        // Update session
        SessionManager.getInstance().setCurrentStudent(currentStudent);
        
        // Update UI
        studentNameLabel.setText(currentStudent.getName());
        studentIdLabel.setText(currentStudent.getStudentId());
        
        // Set fields back to read-only
        setProfileFieldsEditable(false);
        
        showAlert(Alert.AlertType.INFORMATION, "Success", "Profile updated successfully");
    }

    private void loadAvailableCourses() {
        try {
            List<Course> allCourses = DataStorage.getCourses();
            
            // Handle case where currentStudent might be null
            List<String> registeredCourseCodes = (currentStudent != null) ? 
                currentStudent.getRegisteredCourses() : List.of();

            // Filter out courses that student has already registered for
            List<Course> availableCourses = allCourses.stream()
                    .filter(course -> !registeredCourseCodes.contains(course.getCode()))
                    .toList();

            availableCourseList = FXCollections.observableArrayList(availableCourses);
            
            // Update UI on JavaFX Application Thread
            javafx.application.Platform.runLater(() -> {
                if (availableCoursesTable != null) {
                    availableCoursesTable.setItems(availableCourseList);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadRegisteredCourses() {
        try {
            List<Course> allCourses = DataStorage.getCourses();
            
            // Handle case where currentStudent might be null
            List<String> registeredCourseCodes = (currentStudent != null) ? 
                currentStudent.getRegisteredCourses() : List.of();

            // Filter courses that student has registered for
            List<Course> registeredCourses = allCourses.stream()
                    .filter(course -> registeredCourseCodes.contains(course.getCode()))
                    .toList();

            registeredCourseList = FXCollections.observableArrayList(registeredCourses);
            
            // Update UI on JavaFX Application Thread
            javafx.application.Platform.runLater(() -> {
                if (registeredCoursesTable != null) {
                    registeredCoursesTable.setItems(registeredCourseList);
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRegisterCourseAction(ActionEvent event) {
        Course selectedCourse = availableCoursesTable.getSelectionModel().getSelectedItem();
        if (selectedCourse != null) {
            if (selectedCourse.isFull()) {
                showAlert(Alert.AlertType.WARNING, "Registration Failed", "Course is full");
                return;
            }

            // Add course to student
            currentStudent.addCourse(selectedCourse.getCode());
            DataStorage.saveStudent(currentStudent);

            // Update course enrollment count
            selectedCourse.incrementEnrolledStudents();
            DataStorage.saveCourse(selectedCourse);

            // Refresh tables using Platform.runLater to ensure UI update on JavaFX thread
            javafx.application.Platform.runLater(() -> {
                loadAvailableCourses();
                loadRegisteredCourses();
            });

            showAlert(Alert.AlertType.INFORMATION, "Success", "Course registered successfully");
        } else {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please select a course to register");
        }
    }

    @FXML
    private void handleDropCourseAction(ActionEvent event) {
        Course selectedCourse = registeredCoursesTable.getSelectionModel().getSelectedItem();
        if (selectedCourse != null) {
            // Remove course from student
            currentStudent.removeCourse(selectedCourse.getCode());
            DataStorage.saveStudent(currentStudent);

            // Update course enrollment count
            selectedCourse.decrementEnrolledStudents();
            DataStorage.saveCourse(selectedCourse);

            // Refresh tables using Platform.runLater to ensure UI update on JavaFX thread
            javafx.application.Platform.runLater(() -> {
                loadAvailableCourses();
                loadRegisteredCourses();
            });

            showAlert(Alert.AlertType.INFORMATION, "Success", "Course dropped successfully");
        } else {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please select a course to drop");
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