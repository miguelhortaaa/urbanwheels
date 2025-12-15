package pt.ul.fc.css.urbanwheelsjavafx.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import pt.ul.fc.css.urbanwheelsjavafx.api.ApiClient;
import pt.ul.fc.css.urbanwheelsjavafx.dto.ViagemDto;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class HistoricoViagensController {

    @FXML private TableView<ViagemLinhaDto> table;
    @FXML private TableColumn<ViagemLinhaDto, Long> colId;
    @FXML private TableColumn<ViagemLinhaDto, String> colInicio;
    @FXML private TableColumn<ViagemLinhaDto, String> colFim;
    @FXML private TableColumn<ViagemLinhaDto, String> colDuracao;
    @FXML private TableColumn<ViagemLinhaDto, String> colBicicleta;
    @FXML private TableColumn<ViagemLinhaDto, String> colEstacaoOrigem;
    @FXML private TableColumn<ViagemLinhaDto, String> colEstacaoDestino;
    @FXML private Label statusLabel;

    private Long clienteId;
    private final ObservableList<ViagemLinhaDto> data = FXCollections.observableArrayList();

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
        refresh();
    }

    @FXML
    private void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colInicio.setCellValueFactory(new PropertyValueFactory<>("inicio"));
        colFim.setCellValueFactory(new PropertyValueFactory<>("fim"));
        colDuracao.setCellValueFactory(new PropertyValueFactory<>("duracao"));
        colBicicleta.setCellValueFactory(new PropertyValueFactory<>("bicicleta"));
        colEstacaoOrigem.setCellValueFactory(new PropertyValueFactory<>("estacaoOrigem"));
        colEstacaoDestino.setCellValueFactory(new PropertyValueFactory<>("estacaoDestino"));

        table.setItems(data);
    }

    @FXML
    private void onAtualizar() {
        refresh();
    }

    @FXML
    private void onVoltar() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/userDashboard.fxml"));
            Scene scene = new Scene(loader.load(), 900, 500);
            
            Stage stage = new Stage();
            stage.setTitle("UrbanWheels — Dashboard");
            stage.setScene(scene);
            stage.show();

            // Fechar esta janela
            Stage currentStage = (Stage) table.getScene().getWindow();
            currentStage.close();
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erro ao voltar: " + e.getMessage());
        }
    }

    private void refresh() {
        if (clienteId == null) {
            statusLabel.setText("Erro: Cliente não definido.");
            return;
        }

        new Thread(() -> {
            try {
                statusLabel.setText("A carregar...");
                ViagemDto[] viagensArray = ApiClient.getViagensPorCliente(clienteId);

                List<ViagemDto> viagens = Arrays.asList(viagensArray);
                
                // Ordenar por data fimViagem mais recente em cima (nulls por último)
                viagens.sort((v1, v2) -> {
                    if (v1.getFimViagem() == null && v2.getFimViagem() == null) return 0;
                    if (v1.getFimViagem() == null) return 1;
                    if (v2.getFimViagem() == null) return -1;
                    return v2.getFimViagem().compareTo(v1.getFimViagem());
                });

                javafx.application.Platform.runLater(() -> {
                    data.clear();
                    for (ViagemDto viagem : viagens) {
                        try {
                            String modeloBicicleta = "N/A";
                            try {
                                var bicicleta = ApiClient.getBicicletaById(viagem.getBicicletaId());
                                modeloBicicleta = bicicleta.getModelo();
                            } catch (Exception e) {
                                // Ignorar erro
                            }

                            String nomeEstacaoOrigem = "N/A";
                            try {
                                var estacao = ApiClient.getEstacaoById(viagem.getEstacaoOrigemId());
                                nomeEstacaoOrigem = estacao.getNome();
                            } catch (Exception e) {
                                // Ignorar erro
                            }

                            String nomeEstacaoDestino = "N/A";
                            if (viagem.getEstacaoDestinoId() != null) {
                                try {
                                    var estacao = ApiClient.getEstacaoById(viagem.getEstacaoDestinoId());
                                    nomeEstacaoDestino = estacao.getNome();
                                } catch (Exception e) {
                                    // Ignorar erro
                                }
                            } else {
                                nomeEstacaoDestino = "Em curso";
                            }

                            String inicioStr = viagem.getInicioViagem() != null && !viagem.getInicioViagem().isEmpty() ? 
                                viagem.getInicioViagem() : "N/A";
                            String fimStr = viagem.getFimViagem() != null && !viagem.getFimViagem().isEmpty() ? 
                                viagem.getFimViagem() : "Em curso";
                            
                            String duracao = calcularDuracao(inicioStr, fimStr);

                            data.add(new ViagemLinhaDto(
                                viagem.getId(),
                                inicioStr,
                                fimStr,
                                duracao,
                                modeloBicicleta,
                                nomeEstacaoOrigem,
                                nomeEstacaoDestino
                            ));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    statusLabel.setText("Carregadas " + data.size() + " viagens.");
                });
            } catch (Exception e) {
                e.printStackTrace();
                javafx.application.Platform.runLater(() -> {
                    statusLabel.setText("Erro ao carregar viagens: " + e.getMessage());
                });
            }
        }).start();
    }

    private String calcularDuracao(String inicioStr, String fimStr) {
        if (inicioStr == null || inicioStr.isEmpty() || inicioStr.equals("N/A")) return "N/A";
        if (fimStr == null || fimStr.isEmpty() || fimStr.equals("Em curso")) return "Em curso";
        
        try {
            // Tentar vários formatos de data
            DateTimeFormatter[] formatters = {
                DateTimeFormatter.ISO_LOCAL_DATE_TIME,
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"),
                DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS")
            };
            
            LocalDateTime inicio = null;
            LocalDateTime fim = null;
            
            for (DateTimeFormatter formatter : formatters) {
                try {
                    inicio = LocalDateTime.parse(inicioStr, formatter);
                    break;
                } catch (DateTimeParseException e) {
                    // Tentar próximo formato
                }
            }
            
            for (DateTimeFormatter formatter : formatters) {
                try {
                    fim = LocalDateTime.parse(fimStr, formatter);
                    break;
                } catch (DateTimeParseException e) {
                    // Tentar próximo formato
                }
            }
            
            if (inicio == null || fim == null) {
                return "Erro ao calcular";
            }
            
            Duration duracao = Duration.between(inicio, fim);
            long minutos = duracao.toMinutes();
            long segundos = duracao.getSeconds() % 60;
            
            return String.format("%d min %d seg", minutos, segundos);
        } catch (Exception e) {
            return "Erro ao calcular";
        }
    }

    // Classe DTO para a tabela
    public static class ViagemLinhaDto {
        private Long id;
        private String inicio;
        private String fim;
        private String duracao;
        private String bicicleta;
        private String estacaoOrigem;
        private String estacaoDestino;

        public ViagemLinhaDto(Long id, String inicio, String fim, String duracao, 
                             String bicicleta, String estacaoOrigem, String estacaoDestino) {
            this.id = id;
            this.inicio = inicio;
            this.fim = fim;
            this.duracao = duracao;
            this.bicicleta = bicicleta;
            this.estacaoOrigem = estacaoOrigem;
            this.estacaoDestino = estacaoDestino;
        }

        // Getters
        public Long getId() { return id; }
        public String getInicio() { return inicio; }
        public String getFim() { return fim; }
        public String getDuracao() { return duracao; }
        public String getBicicleta() { return bicicleta; }
        public String getEstacaoOrigem() { return estacaoOrigem; }
        public String getEstacaoDestino() { return estacaoDestino; }
    }
}

