package pt.ul.fc.css.urbanwheelsjavafx.controller;

import java.util.Arrays;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import pt.ul.fc.css.urbanwheelsjavafx.api.ApiClient;
import pt.ul.fc.css.urbanwheelsjavafx.dto.EstacaoDto;
import pt.ul.fc.css.urbanwheelsjavafx.dto.PrevisaoDto;
import javafx.scene.control.TableCell;

public class EstacoesController {

  @FXML private TableView<EstacaoDto> table;

  @FXML private TableColumn<EstacaoDto, Long> colId;
  @FXML private TableColumn<EstacaoDto, String> colNome;
  @FXML private TableColumn<EstacaoDto, Double> colLat;
  @FXML private TableColumn<EstacaoDto, Double> colLon;
  @FXML private TableColumn<EstacaoDto, Integer> colCap;
  @FXML private TableColumn<EstacaoDto, String> colPrevisao;
  @FXML private TableColumn<EstacaoDto, Void> colAcoes;

  @FXML private Label statusLabel;

  private final ObservableList<EstacaoDto> data = FXCollections.observableArrayList();

  @FXML
  private void initialize() {
    colId.setCellValueFactory(new PropertyValueFactory<>("id"));
    colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
    colLat.setCellValueFactory(new PropertyValueFactory<>("latitude"));
    colLon.setCellValueFactory(new PropertyValueFactory<>("longitude"));
    colCap.setCellValueFactory(new PropertyValueFactory<>("capacidadeMaxima"));
    colPrevisao.setCellValueFactory(new PropertyValueFactory<>("previsaoTexto"));

    table.setItems(data);
    colAcoes.setCellFactory(tc -> new TableCell<>() {
    private final Button btn = new Button("Detalhes");

    {
      btn.setOnAction(e -> {
        EstacaoDto estacao = getTableView().getItems().get(getIndex());
        abrirDetalhes(estacao);
      });
    }

    @Override
    protected void updateItem(Void item, boolean empty) {
      super.updateItem(item, empty);
      setGraphic(empty ? null : btn);
    }
  });

    // Carrega logo ao abrir
    refresh();
  }

  @FXML
  private void onRefresh() {
    refresh();
  }

  private void refresh() {
    new Thread(() -> {
      try {
        javafx.application.Platform.runLater(() -> statusLabel.setText("A carregar..."));
        EstacaoDto[] arr = ApiClient.listarEstacoes();

        List<EstacaoDto> estacoesList = arr != null ? Arrays.asList(arr) : java.util.Collections.emptyList();
        
        javafx.application.Platform.runLater(() -> {
          data.clear();
          data.addAll(estacoesList);
        });

        // Carregar previsões para cada estação (5 dias)
        for (EstacaoDto estacao : estacoesList) {
          final EstacaoDto estacaoFinal = estacao;
          try {
            // Usar coordenadas com precisão de 6 casas decimais
            double lat = Math.round(estacao.getLatitude() * 1000000.0) / 1000000.0;
            double lon = Math.round(estacao.getLongitude() * 1000000.0) / 1000000.0;
            
            PrevisaoDto previsao = ApiClient.getPrevisao(lat, lon);
            String previsaoTexto = String.format("%.1f°C, %s", previsao.getTemperatura(), previsao.getCondicao());
            javafx.application.Platform.runLater(() -> {
              estacaoFinal.setPrevisaoTexto(previsaoTexto);
              // Forçar atualização da tabela
              int index = data.indexOf(estacaoFinal);
              if (index >= 0) {
                data.set(index, estacaoFinal);
              }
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
            
            // Limitar tamanho mas mostrar mais caracteres
            final String finalErrorMsg = errorMsg.length() > 60 ? errorMsg.substring(0, 60) + "..." : errorMsg;
            javafx.application.Platform.runLater(() -> {
              estacaoFinal.setPrevisaoTexto("Erro: " + finalErrorMsg);
            });
          }
        }

        javafx.application.Platform.runLater(() -> {
          statusLabel.setText("Carregadas " + data.size() + " estações.");
        });
      } catch (Exception e) {
        e.printStackTrace();
        javafx.application.Platform.runLater(() -> {
          statusLabel.setText("Erro ao obter estações: " + e.getMessage());
        });
      }
    }).start();
  }

  @FXML
  private void onBack() {
    // fecha janela e volta para o ecrã anterior
    Stage stage = (Stage) table.getScene().getWindow();
    stage.close();
  }

  private void abrirDetalhes(EstacaoDto selecionada) {
    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/detalhesEstacao.fxml"));
      Scene scene = new Scene(loader.load());

      DetalhesEstacaoController controller = loader.getController();
      controller.setEstacao(selecionada);

      Stage stage = new Stage();
      stage.setTitle("Detalhes da Estação");
      stage.setScene(scene);
      stage.show();
    } catch (Exception e) {
      e.printStackTrace();
      statusLabel.setText("Erro ao abrir detalhes: " + e.getMessage());
    }
  }
}
