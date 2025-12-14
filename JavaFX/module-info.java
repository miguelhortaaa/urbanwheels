module pt.ul.fc.css.urbanwheelsjavafx {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    requires java.net.http;
    requires com.fasterxml.jackson.databind;
    
    opens pt.ul.fc.css.urbanwheelsjavafx.controller to javafx.fxml;
    opens pt.ul.fc.css.urbanwheelsjavafx.dto to com.fasterxml.jackson.databind;

    exports pt.ul.fc.css.urbanwheelsjavafx;
}
