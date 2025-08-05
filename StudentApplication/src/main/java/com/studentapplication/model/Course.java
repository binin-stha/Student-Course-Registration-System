package com.studentapplication.model;

public class Course {
    private String code;
    private String name;
    private String description;
    private int capacity;
    private int enrolledStudents;

    public Course() {}

    public Course(String code, String name, String description, int capacity) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.capacity = capacity;
        this.enrolledStudents = 0;
    }

    // Getters and setters
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int getEnrolledStudents() {
        return enrolledStudents;
    }

    public void setEnrolledStudents(int enrolledStudents) {
        this.enrolledStudents = enrolledStudents;
    }

    public boolean isFull() {
        return enrolledStudents >= capacity;
    }

    public void incrementEnrolledStudents() {
        if (!isFull()) {
            enrolledStudents++;
        }
    }

    public void decrementEnrolledStudents() {
        if (enrolledStudents > 0) {
            enrolledStudents--;
        }
    }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}