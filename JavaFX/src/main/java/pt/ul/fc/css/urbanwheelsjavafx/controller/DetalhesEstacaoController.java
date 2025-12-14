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
import pt.ul.fc.css.urbanwheelsjavafx.dto.BicicletaDto;
import pt.ul.fc.css.urbanwheelsjavafx.dto.EstacaoDto;
import pt.ul.fc.css.urbanwheelsjavafx.dto.ReservaDto;

import java.util.List;
import java.util.stream.Collectors;

public class DetalhesEstacaoController {

  @FXML private Label nomeLabel;
  @FXML private Label latLabel;
  @FXML private Label lonLabel;
  @FXML private Label capLabel;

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

    carregarBicicletas();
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
    Long clienteId = 3L; // TODO: substituir pelo cliente real logado

    new Thread(() -> {
      try {
        // Chama a API para reservar
        ReservaDto reserva = ApiClient.reservarBicicleta(clienteId, bicicletaId, estacao.getId());

        // Atualiza UI no thread principal
        javafx.application.Platform.runLater(() -> {
          bicicletasStatusLabel.setText(
            "Reserva efetuada com sucesso (Bicicleta " + reserva.getBicicletaId() + ")"
          );
          // Opcional: atualizar a lista de bicicletas disponíveis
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
