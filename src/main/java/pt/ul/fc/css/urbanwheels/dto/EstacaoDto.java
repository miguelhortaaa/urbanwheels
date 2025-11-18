package pt.ul.fc.css.urbanwheels.dto;

/**
 * Data Transfer Object para a entidade Estacao.
 * Utilizado para as operações de leitura/escrita via API, para nao expor diretamente a entidade JPA.
 */
public class EstacaoDto {

    private Long id;
    private String nome;
    private double latitude;
    private double longitude;
    private int capacidadeMaxima;

    // Construtor vazio necessário para frameworks de serialização/deserialização.
    public EstacaoDto() {
    }
    // cponstrutor de estacao dto para envio/receção de dados via API
    public EstacaoDto(Long id, String nome, double latitude, double longitude, int capacidadeMaxima) {
        this.id = id;
        this.nome = nome;
        this.latitude = latitude;
        this.longitude = longitude;
        this.capacidadeMaxima = capacidadeMaxima;
    }
    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public int getCapacidadeMaxima() { return capacidadeMaxima; }
    public void setCapacidadeMaxima(int capacidadeMaxima) { this.capacidadeMaxima = capacidadeMaxima; }
}
