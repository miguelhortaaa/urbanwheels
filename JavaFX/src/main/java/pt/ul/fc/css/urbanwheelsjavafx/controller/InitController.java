package pt.ul.fc.css.urbanwheelsjavafx.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import pt.ul.fc.css.urbanwheelsjavafx.api.ApiClient;
import pt.ul.fc.css.urbanwheelsjavafx.dto.ClienteDto;

public class InitController {

  @FXML
  private Label statusLabel;
  @FXML
  private TextField emailField;
  @FXML
  private PasswordField passwordField;

  @FXML
  private void onLogin() {
    String email = emailField.getText();
    String password = passwordField.getText();

    if (email == null || email.isBlank()) {
      statusLabel.setText("Por favor, insira um email.");
      return;
    }

    // Qualquer password é aceite (mock)
    statusLabel.setText("A fazer login...");

    new Thread(() -> {
      try {
        ClienteDto cliente = ApiClient.loginCliente(email);
        
        Platform.runLater(() -> {
          try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/userDashboard.fxml"));
            Scene scene = new Scene(loader.load(), 900, 500);

            UserDashboardController controller = loader.getController();
            controller.setCliente(cliente);

            Stage stage = new Stage();
            stage.setTitle("UrbanWheels — Dashboard");
            stage.setScene(scene);
            stage.show();

            // Fechar a janela de login
            Stage loginStage = (Stage) statusLabel.getScene().getWindow();
            loginStage.close();
          } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erro ao abrir dashboard: " + e.getMessage());
          }
        });
      } catch (Exception e) {
        e.printStackTrace();
        Platform.runLater(() -> {
          statusLabel.setText("Erro ao fazer login: " + e.getMessage());
        });
      }
    }).start();
  }

  @FXML
  private void onExit() {
    Platform.exit();
  }
}
