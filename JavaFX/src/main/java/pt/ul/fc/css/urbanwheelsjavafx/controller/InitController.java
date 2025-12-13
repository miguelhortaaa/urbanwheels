package pt.ul.fc.css.urbanwheelsjavafx.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.application.Platform;

public class InitController {

  @FXML
  private Label statusLabel;

  @FXML
  private void onTest() {
    statusLabel.setText("Botão Testar carregado com sucesso!");
  }

  @FXML
  private void onExit() {
    Platform.exit();
  }
}
