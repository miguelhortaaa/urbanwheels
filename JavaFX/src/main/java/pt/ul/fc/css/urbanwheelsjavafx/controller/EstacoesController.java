package pt.ul.fc.css.urbanwheelsjavafx.controller;

import java.util.Arrays;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import pt.ul.fc.css.urbanwheelsjavafx.api.ApiClient;
import pt.ul.fc.css.urbanwheelsjavafx.dto.EstacaoDto;

public class EstacoesController {

  @FXML private TableView<EstacaoDto> table;

  @FXML private TableColumn<EstacaoDto, Long> colId;
  @FXML private TableColumn<EstacaoDto, String> colNome;
  @FXML private TableColumn<EstacaoDto, Double> colLat;
  @FXML private TableColumn<EstacaoDto, Double> colLon;
  @FXML private TableColumn<EstacaoDto, Integer> colCap;

  @FXML private Label statusLabel;

  private final ObservableList<EstacaoDto> data = FXCollections.observableArrayList();

  @FXML
  private void initialize() {
    colId.setCellValueFactory(new PropertyValueFactory<>("id"));
    colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
    colLat.setCellValueFactory(new PropertyValueFactory<>("latitude"));
    colLon.setCellValueFactory(new PropertyValueFactory<>("longitude"));
    colCap.setCellValueFactory(new PropertyValueFactory<>("capacidadeMaxima"));

    table.setItems(data);

    // Carrega logo ao abrir
    refresh();
  }

  @FXML
  private void onRefresh() {
    refresh();
  }

  private void refresh() {
    try {
      statusLabel.setText("A carregar...");
      EstacaoDto[] arr = ApiClient.get("/estacoes", EstacaoDto[].class);

      data.clear();
      if (arr != null) {
        data.addAll(Arrays.asList(arr));
      }

      statusLabel.setText("Carregadas " + data.size() + " estações.");
    } catch (Exception e) {
        e.printStackTrace();
        statusLabel.setText("Erro ao obter estações: " + e.getMessage());
    }
  }

  @FXML
  private void onBack() {
    // fecha janela e volta para o ecrã anterior
    Stage stage = (Stage) table.getScene().getWindow();
    stage.close();
  }
}
