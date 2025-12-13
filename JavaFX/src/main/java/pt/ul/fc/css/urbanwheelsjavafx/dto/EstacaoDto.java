package pt.ul.fc.css.urbanwheelsjavafx.dto;

public class EstacaoDto {

  private Long id;
  private String nome;
  private double latitude;
  private double longitude;
  private int capacidadeMaxima;

  public EstacaoDto() {}

  public Long getId() { return id; }
  public String getNome() { return nome; }
  public double getLatitude() { return latitude; }
  public double getLongitude() { return longitude; }
  public int getCapacidadeMaxima() { return capacidadeMaxima; }
}
