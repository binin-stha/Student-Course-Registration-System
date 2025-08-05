module com.studentapplication {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.studentapplication to javafx.fxml;
    exports com.studentapplication;
    
    // Controller packages
    opens com.studentapplication.controller to javafx.fxml;
    exports com.studentapplication.controller;
    
    // Model packages
    opens com.studentapplication.model to javafx.fxml;
    exports com.studentapplication.model;
    
    // Util packages
    opens com.studentapplication.util to javafx.fxml;
    exports com.studentapplication.util;
}