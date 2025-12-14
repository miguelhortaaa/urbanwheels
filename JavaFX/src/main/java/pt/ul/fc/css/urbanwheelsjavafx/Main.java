package pt.ul.fc.css.urbanwheelsjavafx;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

  @Override
  public void start(Stage stage) throws Exception {
    FXMLLoader loader = new FXMLLoader(Main.class.getResource("/init.fxml"));
    Scene scene = new Scene(loader.load(), 420, 200);

    stage.setTitle("UrbanWheels JavaFX");
    stage.setScene(scene);
    stage.show();
  }

  public static void main(String[] args) {
    launch(args);
  }
}
