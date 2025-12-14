package pt.ul.fc.css.urbanwheelsjavafx.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import pt.ul.fc.css.urbanwheelsjavafx.dto.EstacaoDto;

public class DetalhesEstacaoController {

  @FXML private Label nomeLabel;
  @FXML private Label latLabel;
  @FXML private Label lonLabel;
  @FXML private Label capLabel;

  // template bicicletas
  @FXML private TableView<BicicletaLinhaDto> bicicletasTable;
  @FXML private TableColumn<BicicletaLinhaDto, Long> colBicicletaId;
  @FXML private TableColumn<BicicletaLinhaDto, String> colBicicletaTipo;
  @FXML private Label bicicletasStatusLabel;

  @FXML private Button btnReservar;
  @FXML private Button btnCancelar;
  @FXML private Button btnLevantar;
  @FXML private Button btnEntregar;

  @FXML
  private void initialize() {
    colBicicletaId.setCellValueFactory(new PropertyValueFactory<>("id"));
    colBicicletaTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
    bicicletasStatusLabel.setText("(por implementar)");
  }

  public void setEstacao(EstacaoDto e) {
    nomeLabel.setText(e.getNome());
    latLabel.setText(String.valueOf(e.getLatitude()));
    lonLabel.setText(String.valueOf(e.getLongitude()));
    capLabel.setText(String.valueOf(e.getCapacidadeMaxima()));

  }

  @FXML
  private void onFechar() {
    Stage stage = (Stage) nomeLabel.getScene().getWindow();
    stage.close();
  }

  // Template para a tabela de bicicletas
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
