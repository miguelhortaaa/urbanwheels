package pt.ul.fc.css.urbanwheelsjavafx.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import pt.ul.fc.css.urbanwheelsjavafx.api.ApiClient;
import pt.ul.fc.css.urbanwheelsjavafx.dto.*;

import java.util.List;
import java.util.Arrays;

public class UserDashboardController {

    @FXML private Label nomeLabel;
    @FXML private Label subscricaoLabel;
    @FXML private Label reservaLabel;
    @FXML private Label bicicletaEmUsoLabel;
    @FXML private Button btnCancelarReserva;
    @FXML private Button btnLevantarBicicleta;
    @FXML private Button btnEntregarBicicleta;
    @FXML private Button btnIrParaEstacoes;
    @FXML private Button btnHistoricoViagens;
    @FXML private Button btnAtualizar;
    @FXML private Button btnLogout;
    @FXML private Label statusLabel;

    private ReservaDto reservaAtual;
    private ViagemDto viagemEmCurso;

    private static ClienteDto currentCliente;
    private ClienteDto pendingCliente; // Para armazenar cliente se setCliente for chamado antes do initialize

    public void setCliente(ClienteDto cliente) {
        if (cliente == null) {
            return;
        }
        currentCliente = cliente;
        pendingCliente = cliente; // Guardar para aplicar depois se as labels ainda não existirem
        
        // Atualizar labels se já existirem
        atualizarLabels();
        atualizarEstado();
    }
    
    private void atualizarLabels() {
        if (currentCliente != null) {
            if (nomeLabel != null) {
                nomeLabel.setText(currentCliente.getNome());
            }
            if (subscricaoLabel != null) {
                subscricaoLabel.setText(currentCliente.getSubscricao() != null ? currentCliente.getSubscricao().name() : "N/A");
            }
        }
    }

    public static ClienteDto getCurrentCliente() {
        return currentCliente;
    }

    @FXML
    private void initialize() {
        btnCancelarReserva.setOnAction(e -> cancelarReserva());
        btnLevantarBicicleta.setOnAction(e -> levantarBicicleta());
        btnEntregarBicicleta.setOnAction(e -> abrirJanelaEntrega());
        btnIrParaEstacoes.setOnAction(e -> irParaEstacoes());
        btnHistoricoViagens.setOnAction(e -> abrirHistoricoViagens());
        btnLogout.setOnAction(e -> logout());
        btnAtualizar.setOnAction(e -> atualizarEstado());

        // Se houver um cliente pendente (definido antes do initialize), aplicar agora
        if (pendingCliente != null) {
            currentCliente = pendingCliente;
            atualizarLabels();
            atualizarEstado();
            pendingCliente = null;
        } else if (currentCliente != null) {
            // Se já houver um cliente definido, atualizar labels
            atualizarLabels();
            atualizarEstado();
        }
    }

    private void atualizarEstado() {
        if (currentCliente == null) return;

        // Carregar reserva atual
        new Thread(() -> {
            try {
                reservaAtual = ApiClient.getReservaAtiva(currentCliente.getId());
                Platform.runLater(() -> {
                    if (reservaAtual != null) {
                        try {
                            BicicletaDto bicicleta = ApiClient.getBicicletaById(reservaAtual.getBicicletaId());
                            reservaLabel.setText("Bicicleta " + bicicleta.getId() +
                                    " na estação " + bicicleta.getEstacaoAssociadaId());
                            btnCancelarReserva.setVisible(true);
                            btnLevantarBicicleta.setVisible(true);
                        } catch (Exception ex) {
                            ex.printStackTrace();
                            reservaLabel.setText("Erro ao obter estação da bicicleta");
                            btnCancelarReserva.setVisible(false);
                            btnLevantarBicicleta.setVisible(false);
                        }
                    } else {
                        reservaLabel.setText("Nenhuma reserva");
                        btnCancelarReserva.setVisible(false);
                        btnLevantarBicicleta.setVisible(false);
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> statusLabel.setText("Erro ao carregar reserva: " + e.getMessage()));
            }
        }).start();

        // Carregar bicicleta em uso
        new Thread(() -> {
            try {
                ViagemDto[] viagensArray = ApiClient.getViagensAtivas(currentCliente.getId());
                List<ViagemDto> viagens = Arrays.asList(viagensArray); // agora é List
                if (!viagens.isEmpty()) {
                    viagemEmCurso = viagens.get(0);
                    Platform.runLater(() -> {
                        bicicletaEmUsoLabel.setText("Bicicleta " + viagemEmCurso.getBicicletaId() +
                                " iniciada na estação " + viagemEmCurso.getEstacaoOrigemId());
                        btnEntregarBicicleta.setVisible(true);
                    });
                } else {
                    viagemEmCurso = null;
                    Platform.runLater(() -> {
                        bicicletaEmUsoLabel.setText("Nenhuma");
                        btnEntregarBicicleta.setVisible(false);
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> statusLabel.setText("Erro ao carregar viagens: " + e.getMessage()));
            }
        }).start();
    }

    private void cancelarReserva() {
        if (reservaAtual == null) return;

        new Thread(() -> {
            try {
                ApiClient.cancelarReserva(currentCliente.getId());
                Platform.runLater(() -> {
                    statusLabel.setText("Reserva cancelada com sucesso");
                    atualizarEstado();
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> statusLabel.setText("Erro ao cancelar reserva: " + e.getMessage()));
            }
        }).start();
    }

    private void levantarBicicleta() {
        if (reservaAtual == null) return;

        new Thread(() -> {
            try {
                BicicletaDto bicicleta = ApiClient.getBicicletaById(reservaAtual.getBicicletaId());
                ApiClient.levantarBicicleta(currentCliente.getId(),
                        bicicleta.getId(), bicicleta.getEstacaoAssociadaId());
                Platform.runLater(() -> {
                    statusLabel.setText("Bicicleta levantada com sucesso");
                    reservaAtual = null;
                    atualizarEstado();
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> statusLabel.setText("Erro ao levantar bicicleta: " + e.getMessage()));
            }
        }).start();
    }

    private void abrirJanelaEntrega() {
        if (viagemEmCurso == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/entregaBicicleta.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.initModality(Modality.APPLICATION_MODAL);

            EntregaBicicletaController ctrl = loader.getController();
            ctrl.setViagem(viagemEmCurso);

            stage.showAndWait();
            atualizarEstado(); // atualizar após entrega
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erro ao abrir janela de entrega: " + e.getMessage());
        }
    }

    private void irParaEstacoes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/estacoes.fxml"));
            Stage newStage = new Stage();
            newStage.setScene(new Scene(loader.load()));
            newStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erro ao abrir Estações: " + e.getMessage());
        }
    }

    private void abrirHistoricoViagens() {
        if (currentCliente == null) {
            statusLabel.setText("Erro: Cliente não encontrado.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/historicoViagens.fxml"));
            Stage newStage = new Stage();
            newStage.setScene(new Scene(loader.load()));
            newStage.setTitle("Histórico de Viagens");
            
            HistoricoViagensController controller = loader.getController();
            controller.setClienteId(currentCliente.getId());
            
            newStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erro ao abrir Histórico de Viagens: " + e.getMessage());
        }
    }

    private void logout() {
        Stage stage = (Stage) statusLabel.getScene().getWindow();
        stage.close();
    }
}
