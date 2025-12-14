package pt.ul.fc.css.urbanwheelsjavafx.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import pt.ul.fc.css.urbanwheelsjavafx.api.ApiClient;
import pt.ul.fc.css.urbanwheelsjavafx.dto.EstacaoDto;
import pt.ul.fc.css.urbanwheelsjavafx.dto.ViagemDto;

import java.util.Arrays;
import java.util.List;

public class EntregaBicicletaController {

    @FXML private ComboBox<EstacaoDto> estacoesComboBox;
    @FXML private Button btnConfirmar;
    @FXML private Button btnCancelar;
    @FXML private Label statusLabel;

    private ViagemDto viagem;

    public void setViagem(ViagemDto viagem) {
        this.viagem = viagem;
        carregarEstacoes();
    }

    private void carregarEstacoes() {
        new Thread(() -> {
            try {
                EstacaoDto[] estacoes = ApiClient.listarEstacoes();
                List<EstacaoDto> lista = Arrays.asList(estacoes);
                Platform.runLater(() -> estacoesComboBox.getItems().setAll(lista));
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> statusLabel.setText("Erro ao carregar estações: " + e.getMessage()));
            }
        }).start();
    }

    @FXML
    private void initialize() {
        btnConfirmar.setOnAction(e -> confirmarEntrega());
        btnCancelar.setOnAction(e -> cancelar());
    }

    private void confirmarEntrega() {
        EstacaoDto estacaoDestino = estacoesComboBox.getValue();
        if (estacaoDestino == null) {
            statusLabel.setText("Selecione uma estação para entregar.");
            return;
        }

        new Thread(() -> {
            try {
                ApiClient.entregarBicicleta(UserDashboardController.getCurrentCliente().getId(),
                        estacaoDestino.getId());
                Platform.runLater(() -> {
                    statusLabel.setText("Bicicleta entregue com sucesso.");
                    fecharJanela();
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> statusLabel.setText("Erro ao entregar: " + e.getMessage()));
            }
        }).start();
    }

    private void cancelar() {
        fecharJanela();
    }

    private void fecharJanela() {
        Stage stage = (Stage) statusLabel.getScene().getWindow();
        stage.close();
    }
}
