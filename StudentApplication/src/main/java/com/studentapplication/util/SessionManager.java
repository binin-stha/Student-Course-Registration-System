package com.studentapplication.util;

import com.studentapplication.model.Student;
import com.studentapplication.model.User;

public class SessionManager {
    private static SessionManager instance;
    private User currentUser;
    private Student currentStudent;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public Student getCurrentStudent() {
        return currentStudent;
    }

    public void setCurrentStudent(Student student) {
        this.currentStudent = student;
    }

    public void clearSession() {
        this.currentUser = null;
        this.currentStudent = null;
    }
}