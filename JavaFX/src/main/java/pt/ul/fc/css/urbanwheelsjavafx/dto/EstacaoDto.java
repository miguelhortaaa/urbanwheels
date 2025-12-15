package pt.ul.fc.css.urbanwheelsjavafx.dto;

import java.util.List;

public class EstacaoDto {
  private Long id;
  private String nome;
  private double latitude;
  private double longitude;
  private int capacidadeMaxima;
  private String previsaoTexto; // Para armazenar a previsão formatada

  private List<Long> bicicletasIds;

  public EstacaoDto() {}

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

  public List<Long> getBicicletasIds() { return bicicletasIds; }
  public void setBicicletasIds(List<Long> bicicletasIds) { this.bicicletasIds = bicicletasIds; }

  public String getPrevisaoTexto() { return previsaoTexto; }
  public void setPrevisaoTexto(String previsaoTexto) { this.previsaoTexto = previsaoTexto; }

  @Override
  public String toString(){ return nome; }
}
