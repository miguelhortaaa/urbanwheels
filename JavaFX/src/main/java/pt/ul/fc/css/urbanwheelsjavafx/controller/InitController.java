package pt.ul.fc.css.urbanwheelsjavafx.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;




public class InitController {

  @FXML
  private Label statusLabel;

  @FXML
  private void onTest() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/estacoes.fxml"));
            Scene scene = new Scene(loader.load(), 900, 500);

            Stage stage = new Stage();
            stage.setTitle("UrbanWheels — Estações");
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            statusLabel.setText("Erro ao abrir Estações: " + e.getMessage());
        }
    }

  @FXML
  private void onExit() {
    Platform.exit();
  }
}
