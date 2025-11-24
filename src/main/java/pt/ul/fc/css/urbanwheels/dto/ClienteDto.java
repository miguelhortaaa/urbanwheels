package pt.ul.fc.css.urbanwheels.dto;

import pt.ul.fc.css.urbanwheels.enums.TipoSubscricao;
import java.util.List;

/**
 * Data Transfer Object para a entidade Cliente.
 */
public class ClienteDto {

    private Long id;
    private String nome;
    private String email;
    private TipoSubscricao subscricao;
    private List<Long> viagensIds;

    public ClienteDto() {}

    public ClienteDto(Long id, String nome, String email, TipoSubscricao subscricao, List<Long> viagensIds) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.subscricao = subscricao;
        this.viagensIds = viagensIds;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public TipoSubscricao getSubscricao() { return subscricao; }
    public void setSubscricao(TipoSubscricao subscricao) { this.subscricao = subscricao; }

    public List<Long> getViagensIds() { return viagensIds; }
    public void setViagensIds(List<Long> viagensIds) { this.viagensIds = viagensIds; }
}
