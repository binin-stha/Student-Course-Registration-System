package com.studentapplication.controller;

import com.studentapplication.model.Student;
import com.studentapplication.util.DataStorage;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class RegisterController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField studentIdField;

    @FXML
    private TextField nameField;

    @FXML
    private void handleRegisterButtonAction(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String studentId = studentIdField.getText();
        String name = nameField.getText();

        if (username.isEmpty() || password.isEmpty() || studentId.isEmpty() || name.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Registration Failed", "Please fill in all fields.");
            return;
        }

        // Check if username already exists
        List<com.studentapplication.model.User> users = DataStorage.getUsers();
        boolean usernameExists = users.stream()
                .anyMatch(user -> user.getUsername().equals(username));

        if (usernameExists) {
            showAlert(Alert.AlertType.ERROR, "Registration Failed", "Username already exists. Please choose a different username.");
            return;
        }

        // Create new student
        Student student = new Student(username, password, studentId, name);
        DataStorage.saveUser(student); // Save as user
        DataStorage.saveStudent(student); // Save as student

        showAlert(Alert.AlertType.INFORMATION, "Registration Successful", "Student account created successfully.");

        // Clear fields
        usernameField.clear();
        passwordField.clear();
        studentIdField.clear();
        nameField.clear();
    }

    @FXML
    private void handleBackToLoginAction(ActionEvent event) {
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