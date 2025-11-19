package pt.ul.fc.css.urbanwheels.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pt.ul.fc.css.urbanwheels.dto.BicicletaDto;
import pt.ul.fc.css.urbanwheels.entities.Bicicleta;
import pt.ul.fc.css.urbanwheels.entities.Estacao;
import pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta;
import pt.ul.fc.css.urbanwheels.exceptions.BicicletaNotFoundException;
import pt.ul.fc.css.urbanwheels.exceptions.EstacaoNotFoundException;
import pt.ul.fc.css.urbanwheels.repository.BicicletaRepository;
import pt.ul.fc.css.urbanwheels.repository.EstacaoRepository;

import pt.ul.fc.css.urbanwheels.dto.EstacaoDto;

@Service
public class BicicletaService {

    @Autowired
    private BicicletaRepository bicicletaRepository;

    @Autowired
    private EstacaoRepository estacaoRepository;


    // CRUD
    public List<BicicletaDto> getAllBicicletas() {
        return bicicletaRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public BicicletaDto getBicicletaById(Long id) {
        Bicicleta b = bicicletaRepository.findById(id)
                .orElseThrow(() -> new BicicletaNotFoundException(id));
        return mapToDto(b);
    }

    public List<BicicletaDto> getBicicletasByEstado(EstadoBicicleta estado) {
        return bicicletaRepository.findByEstado(estado).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public BicicletaDto changeEstado(Long bicicletaId, EstadoBicicleta novoEstado) {
        Bicicleta bike = bicicletaRepository.findById(bicicletaId)
                .orElseThrow(() -> new BicicletaNotFoundException(bicicletaId));

        // Verificar se o estado da bicicleta nao eh EM_USO ou EM_MANUTENCAO
        if (bike.getEstado() == EstadoBicicleta.EM_USO && novoEstado == EstadoBicicleta.EM_MANUTENCAO) {
            throw new IllegalStateException(
                    "Não é possível colocar a bicicleta " + bicicletaId +
                    " em manutenção enquanto está EM_USO ou EM_MANUTENCAO."
            );
        }

        bike.setEstado(novoEstado);
        bicicletaRepository.save(bike);

        return mapToDto(bike);
    }

    @Transactional
    public BicicletaDto createBicicleta(BicicletaDto dto) {

        // Verificar se o estado da bicicleta nao eh EM_USO ou EM_MANUTENCAO
        if (dto.getEstado() == EstadoBicicleta.EM_USO || dto.getEstado() == EstadoBicicleta.EM_MANUTENCAO) {
            throw new IllegalArgumentException(
                    "Não é possível criar uma bicicleta com estado " + dto.getEstado() +
                    ". Deve iniciar como DISPONIVEL."
            );
        }

        Bicicleta b = mapToEntity(dto);

        // Se o DTO incluir uma estação associar a bicicleta
        if (dto.getEstacaoAtual() != null && dto.getEstacaoAtual().getId() != null) {
            Estacao estacao = estacaoRepository.findById(dto.getEstacaoAtual().getId())
                    .orElseThrow(() -> new EstacaoNotFoundException(dto.getEstacaoAtual().getId()));

            // Check station capacity
            if (estacao.getBicicletas().size() >= estacao.getCapacidadeMaxima()) {
                throw new IllegalStateException(
                        "Não é possível adicionar bicicleta à estação " + estacao.getNome() +
                        ". Capacidade máxima atingida (" + estacao.getCapacidadeMaxima() + ")."
                );
            }

            estacao.addBicicleta(b);
            estacaoRepository.save(estacao);
        } else {
            bicicletaRepository.save(b);
        }

        return mapToDto(b);
    }


    @Transactional
    public BicicletaDto moverBicicleta(Long bId, Long estacaoId) {
        Bicicleta b = bicicletaRepository.findById(bId)
                .orElseThrow(() -> new BicicletaNotFoundException(bId));

        // Só pode mover bicicletas DISPONIVEIS
        if (b.getEstado() != EstadoBicicleta.DISPONIVEL) {
            throw new IllegalStateException(
                    "Só é possível mover bicicletas DISPONIVEIS. A bicicleta " +
                    bId + " está " + b.getEstado()
            );
        }

        Estacao estacao = estacaoRepository.findById(estacaoId)
                .orElseThrow(() -> new EstacaoNotFoundException(estacaoId));

        // Check station capacity
        if (estacao.getBicicletas().size() >= estacao.getCapacidadeMaxima()) {
            throw new IllegalStateException(
                    "Não é possível mover a bicicleta para a estação " + estacao.getNome() +
                    ". Capacidade máxima atingida."
            );
        }

        estacao.addBicicleta(b);
        estacaoRepository.save(estacao);

        return mapToDto(b);
    }

    
    // Mapping
    public BicicletaDto mapToDto(Bicicleta b) {
        EstacaoDto estacaoDto = null;
        if (b.getEstacaoAtual() != null) {
            estacaoDto = new EstacaoDto(
                b.getEstacaoAtual().getId(),
                b.getEstacaoAtual().getNome(),
                b.getEstacaoAtual().getLatitude(),
                b.getEstacaoAtual().getLongitude(),
                b.getEstacaoAtual().getCapacidadeMaxima(),
                null
            );
        }
        return new BicicletaDto(
            b.getId(),
            b.getModelo(),
            b.getEstado(),
            estacaoDto
        );
    }

    public Bicicleta mapToEntity(BicicletaDto dto) {
        Bicicleta b = new Bicicleta();
        b.setId(dto.getId());
        b.setModelo(dto.getModelo());
        b.setEstado(dto.getEstado());
        return b;
    }
}
