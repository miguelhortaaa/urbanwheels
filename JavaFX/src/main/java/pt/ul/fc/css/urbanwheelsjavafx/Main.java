package pt.ul.fc.css.urbanwheelsjavafx;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class Main extends Application {

  @Override
  public void start(Stage stage) {
    stage.setTitle("UrbanWheels JavaFX");
    stage.setScene(new Scene(new Label("OK"), 300, 120));
    stage.show();
  }

  public static void main(String[] args) {
    launch(args);
  }
}
