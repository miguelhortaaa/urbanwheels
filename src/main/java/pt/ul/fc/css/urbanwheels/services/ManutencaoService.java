package pt.ul.fc.css.urbanwheels.services;

import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pt.ul.fc.css.urbanwheels.dto.ManutencaoDto;
import pt.ul.fc.css.urbanwheels.entities.Admin;
import pt.ul.fc.css.urbanwheels.entities.Bicicleta;
import pt.ul.fc.css.urbanwheels.entities.Manutencao;
import pt.ul.fc.css.urbanwheels.entities.Utilizador;
import pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta;
import pt.ul.fc.css.urbanwheels.exceptions.BicicletaNotFoundException;
import pt.ul.fc.css.urbanwheels.exceptions.BusinessRuleException;
import pt.ul.fc.css.urbanwheels.exceptions.UtilizadorNotFoundException;
import pt.ul.fc.css.urbanwheels.repository.AdminRepository;
import pt.ul.fc.css.urbanwheels.repository.BicicletaRepository;
import pt.ul.fc.css.urbanwheels.repository.ManutencaoRepository;
import pt.ul.fc.css.urbanwheels.repository.UtilizadorRepository;

@Service
public class ManutencaoService {

  @Autowired private ManutencaoRepository manutencaoRepository;

  @Autowired private BicicletaRepository bicicletaRepository;

  @Autowired private UtilizadorRepository utilizadorRepository;

  @Autowired private AdminRepository adminRepository;

  @Transactional
  public ManutencaoDto iniciarManutencao(
      Long adminId, Long bicicletaId, String descricao, double custo) {

    // Verificar se o utilizador existe e é um Admin
    Utilizador utilizador =
        utilizadorRepository
            .findById(adminId)
            .orElseThrow(() -> new UtilizadorNotFoundException(adminId));

    if (!(utilizador instanceof Admin)) {
      throw new BusinessRuleException(
          "O utilizador com id "
              + adminId
              + " não é um administrador. "
              + "Apenas administradores podem registar manutenções.");
    }

    Admin admin = (Admin) utilizador;

    // Usar lock pessimista para evitar modificações concorrentes
    Bicicleta b =
        bicicletaRepository
            .findByIdWithLock(bicicletaId)
            .orElseThrow(() -> new BicicletaNotFoundException(bicicletaId));

    // VERIFICAÇÃO ADICIONADA: A bicicleta deve estar DISPONIVEL para iniciar manutenção
    if (b.getEstado() != EstadoBicicleta.DISPONIVEL) {
      throw new BusinessRuleException(
          "Não é possível iniciar manutenção na bicicleta "
              + bicicletaId
              + ". A bicicleta deve estar DISPONIVEL, mas está "
              + b.getEstado()
              + ".");
    }

    // Verificar se já existe manutenção em curso
    boolean isEmManutencao =
        manutencaoRepository.findByBicicletaIdAndDataFimIsNull(bicicletaId).size() > 0;

    if (isEmManutencao) {
      throw new IllegalStateException(
          "A bicicleta " + bicicletaId + " já possui uma manutenção em curso.");
    }

    // Colocar bicicleta em manutenção
    b.setEstado(EstadoBicicleta.EM_MANUTENCAO);

    Manutencao m = new Manutencao();
    m.setDescricao(descricao);
    m.setCusto(custo);
    m.setDataInicio(LocalDateTime.now());
    m.setBicicleta(b);
    m.setAdmin(admin);

    manutencaoRepository.save(m);
    bicicletaRepository.save(b);

    return mapToDto(m);
  }

  @Transactional
  public ManutencaoDto finalizarManutencao(Long adminId, Long bicicletaId) {

    // Verificar se o utilizador existe e é um Admin
    Utilizador utilizador =
        utilizadorRepository
            .findById(adminId)
            .orElseThrow(() -> new UtilizadorNotFoundException(adminId));

    if (!(utilizador instanceof Admin)) {
      throw new BusinessRuleException(
          "O utilizador com id "
              + adminId
              + " não é um administrador. "
              + "Apenas administradores podem finalizar manutenções.");
    }

    // Usar lock pessimista para evitar modificações concorrentes
    Bicicleta b =
        bicicletaRepository
            .findByIdWithLock(bicicletaId)
            .orElseThrow(() -> new BicicletaNotFoundException(bicicletaId));

    Manutencao manutencao =
        manutencaoRepository.findTopByBicicletaIdOrderByDataInicioDesc(bicicletaId);

    if (manutencao == null || manutencao.getDataFim() != null) {
      throw new IllegalStateException(
          "A bicicleta " + bicicletaId + " não possui manutenção em curso.");
    }

    manutencao.setDataFim(LocalDateTime.now());
    b.setEstado(EstadoBicicleta.DISPONIVEL);

    manutencaoRepository.save(manutencao);
    bicicletaRepository.save(b);

    return mapToDto(manutencao);
  }

  public ManutencaoDto mapToDto(Manutencao m) {
    return new ManutencaoDto(
        m.getId(),
        m.getDataInicio(),
        m.getDataFim(),
        m.getDescricao(),
        m.getCusto(),
        m.getBicicleta().getId());
  }
}
