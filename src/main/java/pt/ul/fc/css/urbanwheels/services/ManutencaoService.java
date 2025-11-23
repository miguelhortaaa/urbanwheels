package pt.ul.fc.css.urbanwheels.services;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pt.ul.fc.css.urbanwheels.dto.ManutencaoDto;
import pt.ul.fc.css.urbanwheels.entities.Bicicleta;
import pt.ul.fc.css.urbanwheels.entities.Manutencao;
import pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta;
import pt.ul.fc.css.urbanwheels.exceptions.BicicletaNotFoundException;
import pt.ul.fc.css.urbanwheels.repository.BicicletaRepository;
import pt.ul.fc.css.urbanwheels.repository.ManutencaoRepository;

@Service
public class ManutencaoService {

    @Autowired
    private ManutencaoRepository manutencaoRepository;

    @Autowired
    private BicicletaRepository bicicletaRepository;

    @Transactional
    public ManutencaoDto iniciarManutencao(Long bicicletaId, String descricao, double custo) {

        Bicicleta b = bicicletaRepository.findById(bicicletaId)
                .orElseThrow(() -> new BicicletaNotFoundException(bicicletaId));

        boolean isEmManutencao = manutencaoRepository
            .findByBicicletaIdAndDataFimIsNull(bicicletaId)
            .size() > 0;

        if (isEmManutencao) {
            throw new IllegalStateException("A bicicleta " + bicicletaId +
                    " já possui uma manutenção em curso.");
        }

        // put bike in maintenance
        b.setEstado(EstadoBicicleta.EM_MANUTENCAO);

        Manutencao m = new Manutencao();
        m.setDescricao(descricao);
        m.setCusto(custo);
        m.setDataInicio(LocalDateTime.now());
        m.setBicicleta(b);

        manutencaoRepository.save(m);

        return mapToDto(m);
    }

    @Transactional
    public ManutencaoDto finalizarManutencao(Long bicicletaId) {

        Bicicleta b = bicicletaRepository.findById(bicicletaId)
                .orElseThrow(() -> new BicicletaNotFoundException(bicicletaId));

        Manutencao manutencao = manutencaoRepository
                .findTopByBicicletaIdOrderByDataInicioDesc(bicicletaId);

        if (manutencao == null || manutencao.getDataFim() != null) {
            throw new IllegalStateException(
                "A bicicleta " + bicicletaId + " não possui manutenção em curso."
            );
        }

        manutencao.setDataFim(LocalDateTime.now());
        b.setEstado(EstadoBicicleta.DISPONIVEL);

        manutencaoRepository.save(manutencao);

        return mapToDto(manutencao);
    }


    public ManutencaoDto mapToDto(Manutencao m) {
        return new ManutencaoDto(
            m.getId(),
            m.getDataInicio(),
            m.getDataFim(),
            m.getDescricao(),
            m.getCusto(),
            m.getBicicleta().getId()
        );
    }
}
