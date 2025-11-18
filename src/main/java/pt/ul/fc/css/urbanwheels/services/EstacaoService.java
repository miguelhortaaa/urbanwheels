package pt.ul.fc.css.urbanwheels.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pt.ul.fc.css.urbanwheels.dto.EstacaoDto;
import pt.ul.fc.css.urbanwheels.entities.Estacao;
import pt.ul.fc.css.urbanwheels.repository.EstacaoRepository;


/**
 * Serviço responsável pela lógica de negócio das estações.
 * é como que uma camada intermédia entre o controlador e a camada de dados.
 */
@Service
public class EstacaoService {

    @Autowired
    private EstacaoRepository estacaoRepository;

    // obtém lista de todas as estações
    public List<EstacaoDto> getAllEstacoes() {
        List<Estacao> estacoes = estacaoRepository.findAll(); 
        return estacoes.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    // obtém estação por id
    public EstacaoDto getEstacaoById(Long id) {
        Optional<Estacao> estacaoOpt = estacaoRepository.findById(id);
        if (estacaoOpt.isEmpty()) {
            return null;
        }
        return mapToDto(estacaoOpt.get());
    }


    // cria uma nova estação, utilizando @Transactional para garantir atomicidade
    @Transactional
    public EstacaoDto createEstacao(EstacaoDto dto) {
        Estacao estacao = mapToEntity(dto);
        Estacao saved = estacaoRepository.save(estacao);
        return mapToDto(saved);
    }

    // métodos auxiliares de mapeamento entre entidade e DTO

    private EstacaoDto mapToDto(Estacao estacao) {
        return new EstacaoDto(
                estacao.getId(),
                estacao.getNome(),
                estacao.getLatitude(),
                estacao.getLongitude(),
                estacao.getCapacidadeMaxima()
        );
    }

    private Estacao mapToEntity(EstacaoDto dto) {
        Estacao estacao = new Estacao();
        estacao.setId(dto.getId()); // pode ser null numa criação
        estacao.setNome(dto.getNome());
        estacao.setLatitude(dto.getLatitude());
        estacao.setLongitude(dto.getLongitude());
        estacao.setCapacidadeMaxima(dto.getCapacidadeMaxima());
        return estacao;
    }
}
