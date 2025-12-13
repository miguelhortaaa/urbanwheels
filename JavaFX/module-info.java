module pt.ul.fc.css.urbanwheelsjavafx {
  requires javafx.controls;
  requires javafx.fxml;
  requires javafx.graphics;

  opens pt.ul.fc.css.urbanwheelsjavafx.controller to javafx.fxml;
  exports pt.ul.fc.css.urbanwheelsjavafx;
}
