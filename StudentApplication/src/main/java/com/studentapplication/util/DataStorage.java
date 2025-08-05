package com.studentapplication.util;

import com.studentapplication.model.Course;
import com.studentapplication.model.Student;
import com.studentapplication.model.User;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DataStorage {
    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = DATA_DIR + "/users.txt";
    private static final String STUDENTS_FILE = DATA_DIR + "/students.txt";
    private static final String COURSES_FILE = DATA_DIR + "/courses.txt";

    // Initialize data directory
    public static void initializeDataDirectory() {
        File dataDir = new File(DATA_DIR);
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }

        // Create files if they don't exist
        createFileIfNotExists(USERS_FILE);
        createFileIfNotExists(STUDENTS_FILE);
        createFileIfNotExists(COURSES_FILE);

        // Add default admin user if users file is empty
        if (getUsers().isEmpty()) {
            User admin = new User("admin", "admin123", "admin");
            saveUser(admin);
        }
    }

    private static void createFileIfNotExists(String filePath) {
        File file = new File(filePath);
        try {
            if (!file.exists()) {
                file.createNewFile();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // User methods
    public static List<User> getUsers() {
        List<User> users = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    User user = new User(parts[0], parts[1], parts[2]);
                    users.add(user);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return users;
    }

    public static void saveUser(User user) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USERS_FILE, true))) {
            writer.println(user.getUsername() + "," + user.getPassword() + "," + user.getRole());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Student methods
    public static List<Student> getStudents() {
        List<Student> students = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(STUDENTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    // Create student with basic information
                    Student student = null;
                    if (parts.length >= 7) {
                        // New format with email, program, semester
                        student = new Student(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6]);
                    } else {
                        // Old format without email, program, semester
                        student = new Student(parts[0], parts[1], parts[2], parts[3]);
                    }
                    
                    // Load registered courses (if any)
                    for (int i = 7; i < parts.length; i++) {
                        student.addCourse(parts[i]);
                    }
                    students.add(student);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return students;
    }

    public static void saveStudent(Student student) {
        List<Student> students = getStudents();
        // Remove existing student with same username if exists
        students.removeIf(s -> s.getUsername().equals(student.getUsername()));

        // Add the updated student
        students.add(student);

        // Rewrite the file
        try (PrintWriter writer = new PrintWriter(new FileWriter(STUDENTS_FILE))) {
            for (Student s : students) {
                writer.print(s.getUsername() + "," + s.getPassword() + "," + s.getStudentId() + "," + s.getName() + 
                            "," + (s.getEmail() != null ? s.getEmail() : "") + "," + 
                            (s.getProgram() != null ? s.getProgram() : "") + "," + 
                            (s.getSemester() != null ? s.getSemester() : ""));
                for (String course : s.getRegisteredCourses()) {
                    writer.print("," + course);
                }
                writer.println();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Student findStudentByUsername(String username) {
        return getStudents().stream()
                .filter(student -> student.getUsername().equals(username))
                .findFirst()
                .orElse(null);
    }

    // Course methods
    public static List<Course> getCourses() {
        List<Course> courses = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(COURSES_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 5) {
                    Course course = new Course(parts[0], parts[1], parts[2], Integer.parseInt(parts[3]));
                    course.setEnrolledStudents(Integer.parseInt(parts[4]));
                    courses.add(course);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return courses;
    }

    public static void saveCourse(Course course) {
        List<Course> courses = getCourses();
        // Remove existing course with same code if exists
        courses.removeIf(c -> c.getCode().equals(course.getCode()));

        // Add the updated course
        courses.add(course);

        // Rewrite the file
        try (PrintWriter writer = new PrintWriter(new FileWriter(COURSES_FILE))) {
            for (Course c : courses) {
                writer.println(c.getCode() + "," + c.getName() + "," + c.getDescription() + "," + 
                             c.getCapacity() + "," + c.getEnrolledStudents());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Course findCourseByCode(String code) {
        return getCourses().stream()
                .filter(course -> course.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }

    public static void deleteCourse(String code) {
        List<Course> courses = getCourses();
        courses.removeIf(course -> course.getCode().equals(code));

        // Rewrite the file
        try (PrintWriter writer = new PrintWriter(new FileWriter(COURSES_FILE))) {
            for (Course c : courses) {
                writer.println(c.getCode() + "," + c.getName() + "," + c.getDescription() + "," + 
                             c.getCapacity() + "," + c.getEnrolledStudents());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}