package pt.ul.fc.css.urbanwheels.dto;

import java.util.List;

/**
 * Data Transfer Object para a entidade Admin.
 */
public class AdminDto {

    private Long id;
    private String nome;
    private String email;
    private List<Long> manutencoesIds;

    public AdminDto() {}

    public AdminDto(Long id, String nome, String email, List<Long> manutencoesIds) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.manutencoesIds = manutencoesIds;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public List<Long> getManutencoesIds() { return manutencoesIds; }
    public void setManutencoesIds(List<Long> manutencoesIds) { this.manutencoesIds = manutencoesIds; }
}
