package pt.ul.fc.css.urbanwheelsjavafx.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.util.Callback;
import pt.ul.fc.css.urbanwheelsjavafx.api.ApiClient;
import pt.ul.fc.css.urbanwheelsjavafx.controller.UserDashboardController;
import pt.ul.fc.css.urbanwheelsjavafx.dto.BicicletaDto;
import pt.ul.fc.css.urbanwheelsjavafx.dto.EstacaoDto;
import pt.ul.fc.css.urbanwheelsjavafx.dto.PrevisaoDto;
import pt.ul.fc.css.urbanwheelsjavafx.dto.ReservaDto;

import java.util.List;
import java.util.stream.Collectors;

public class DetalhesEstacaoController {

  @FXML private Label nomeLabel;
  @FXML private Label latLabel;
  @FXML private Label lonLabel;
  @FXML private Label capLabel;
  @FXML private Label previsaoLabel;

  // template bicicletas
  @FXML private TableView<BicicletaLinhaDto> bicicletasTable;
  @FXML private TableColumn<BicicletaLinhaDto, Long> colBicicletaId;
  @FXML private TableColumn<BicicletaLinhaDto, String> colBicicletaTipo;
  @FXML private TableColumn<BicicletaLinhaDto, Void> colAcoes;
  @FXML private Label bicicletasStatusLabel;

  @FXML private Button btnReservar;
  // Só mostra bicicletas disponiveis
  // @FXML private Button btnCancelar; 
  // @FXML private Button btnLevantar;
  // @FXML private Button btnEntregar;
  private EstacaoDto estacao;

  @FXML
  private void initialize() {
    colBicicletaId.setCellValueFactory(new PropertyValueFactory<>("id"));
    colBicicletaTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));

    // Se colAcoes existir no FXML e quiseres botão "Reservar" em cada linha
    if (colAcoes != null) {
      colAcoes.setCellFactory(new Callback<>() {
        @Override
        public TableCell<BicicletaLinhaDto, Void> call(TableColumn<BicicletaLinhaDto, Void> param) {
          return new TableCell<>() {
            private final Button btn = new Button("Reservar");

            {
              btn.setOnAction(e -> {
                BicicletaLinhaDto bicicleta = getTableView().getItems().get(getIndex());
                reservarBicicleta(bicicleta.getId());
              });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
              super.updateItem(item, empty);
              setGraphic(empty ? null : btn);
            }
          };
        }
      });
    }

    bicicletasStatusLabel.setText("(por implementar)");
  }


  public void setEstacao(EstacaoDto e) {
    this.estacao = e;
    nomeLabel.setText(e.getNome());
    latLabel.setText(String.valueOf(e.getLatitude()));
    lonLabel.setText(String.valueOf(e.getLongitude()));
    capLabel.setText(String.valueOf(e.getCapacidadeMaxima()));
    previsaoLabel.setText("A carregar...");

    carregarBicicletas();
    carregarPrevisao();
  }

  private void carregarPrevisao() {
    new Thread(() -> {
      try {
        // Usar coordenadas com precisão de 6 casas decimais
        double lat = Math.round(estacao.getLatitude() * 1000000.0) / 1000000.0;
        double lon = Math.round(estacao.getLongitude() * 1000000.0) / 1000000.0;
        
        PrevisaoDto previsao = ApiClient.getPrevisao(lat, lon);
        String previsaoTexto = String.format("%.1f°C, %s", previsao.getTemperatura(), previsao.getCondicao());
        javafx.application.Platform.runLater(() -> {
          previsaoLabel.setText(previsaoTexto);
        });
      } catch (Exception e) {
        e.printStackTrace();
        String errorMsg = e.getMessage() != null ? e.getMessage() : "Erro desconhecido";
        
        // Tentar extrair mensagem do JSON de erro
        if (errorMsg.contains("message")) {
          try {
            int startIdx = errorMsg.indexOf("\"message\":\"") + 11;
            int endIdx = errorMsg.indexOf("\"", startIdx);
            if (endIdx > startIdx) {
              errorMsg = errorMsg.substring(startIdx, endIdx);
            }
          } catch (Exception ex) {
            // Se falhar, usar mensagem original
          }
        } else if (errorMsg.contains(":")) {
          // Extrair parte após os dois pontos
          int colonIdx = errorMsg.indexOf(":");
          if (colonIdx >= 0 && colonIdx < errorMsg.length() - 1) {
            errorMsg = errorMsg.substring(colonIdx + 1).trim();
          }
        }
        
        // Mostrar mensagem completa (ou pelo menos mais caracteres)
        final String finalErrorMsg = errorMsg.length() > 80 ? errorMsg.substring(0, 80) + "..." : errorMsg;
        javafx.application.Platform.runLater(() -> {
          previsaoLabel.setText("Erro: " + finalErrorMsg);
        });
      }
    }).start();
  }

  private void carregarBicicletas() {
    try {
      List<BicicletaDto> bicicletas = estacao.getBicicletasIds().stream()
        .map(id -> {
          try {
            return ApiClient.getBicicletaById(id);
          } catch (Exception ex) {
            ex.printStackTrace();
            return null;
          }
        })
        .filter(b -> b != null && b.getEstado().name().equals("DISPONIVEL"))
        .collect(Collectors.toList());

      List<BicicletaLinhaDto> linhas = bicicletas.stream()
        .map(b -> new BicicletaLinhaDto(b.getId(), b.getModelo()))
        .collect(Collectors.toList());

      bicicletasTable.getItems().setAll(linhas);
      bicicletasStatusLabel.setText("Bicicletas carregadas: " + linhas.size());
    } catch (Exception ex) {
      bicicletasStatusLabel.setText("Erro ao carregar bicicletas: " + ex.getMessage());
      ex.printStackTrace();
    }
  }

  private void reservarBicicleta(Long bicicletaId) {
    Long clienteId = UserDashboardController.getCurrentCliente() != null ? 
        UserDashboardController.getCurrentCliente().getId() : 3L;

    new Thread(() -> {
      try {
        // Primeiro, obter a previsão do tempo para a estação de origem
        PrevisaoDto previsao = null;
        String previsaoTexto = "";
        try {
          previsao = ApiClient.getPrevisao(estacao.getLatitude(), estacao.getLongitude());
          previsaoTexto = String.format("Previsão: %.1f°C, %s", previsao.getTemperatura(), previsao.getCondicao());
        } catch (Exception e) {
          e.printStackTrace();
          previsaoTexto = "Previsão: Não disponível";
        }

        // Chama a API para reservar
        ReservaDto reserva = ApiClient.reservarBicicleta(clienteId, bicicletaId, estacao.getId());

        // Atualiza UI no thread principal
        final String previsaoFinal = previsaoTexto;
        javafx.application.Platform.runLater(() -> {
          String mensagem = String.format(
            "Reserva efetuada com sucesso (Bicicleta %d)\n%s",
            reserva.getBicicletaId(),
            previsaoFinal
          );
          bicicletasStatusLabel.setText(mensagem);
          
          // Mostrar diálogo com a previsão
          javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
            javafx.scene.control.Alert.AlertType.INFORMATION
          );
          alert.setTitle("Reserva Efetuada");
          alert.setHeaderText("Reserva realizada com sucesso!");
          alert.setContentText(String.format(
            "Bicicleta %d reservada na estação %s.\n\n%s",
            reserva.getBicicletaId(),
            estacao.getNome(),
            previsaoFinal
          ));
          alert.showAndWait();
          
          // Atualizar a lista de bicicletas disponíveis
          carregarBicicletas();
        });
      } catch (Exception ex) {
        ex.printStackTrace();
        javafx.application.Platform.runLater(() -> 
          bicicletasStatusLabel.setText("Erro ao reservar: " + ex.getMessage())
        );
      }
    }).start();
  }


  @FXML
  private void onFechar() {
    Stage stage = (Stage) nomeLabel.getScene().getWindow();
    stage.close();
  }

  // Classe para a tabela de bicicletas
  public static class BicicletaLinhaDto {
      private Long id;
      private String tipo;

      public BicicletaLinhaDto() {}
      public BicicletaLinhaDto(Long id, String tipo) {
          this.id = id;
          this.tipo = tipo;
      }

      public Long getId() { return id; }
      public void setId(Long id) { this.id = id; }

      public String getTipo() { return tipo; }
      public void setTipo(String tipo) { this.tipo = tipo; }
  }
}
