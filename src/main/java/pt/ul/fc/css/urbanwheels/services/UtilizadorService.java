package pt.ul.fc.css.urbanwheels.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pt.ul.fc.css.urbanwheels.dto.AdminDto;
import pt.ul.fc.css.urbanwheels.dto.ClienteDto;
import pt.ul.fc.css.urbanwheels.entities.Admin;
import pt.ul.fc.css.urbanwheels.entities.Cliente;
import pt.ul.fc.css.urbanwheels.entities.Manutencao;
import pt.ul.fc.css.urbanwheels.entities.Utilizador;
import pt.ul.fc.css.urbanwheels.entities.Viagem;
import pt.ul.fc.css.urbanwheels.enums.TipoSubscricao;
import pt.ul.fc.css.urbanwheels.exceptions.BusinessRuleException;
import pt.ul.fc.css.urbanwheels.exceptions.UtilizadorNotFoundException;
import pt.ul.fc.css.urbanwheels.repository.AdminRepository;
import pt.ul.fc.css.urbanwheels.repository.ClienteRepository;
import pt.ul.fc.css.urbanwheels.repository.UtilizadorRepository;

@Service
public class UtilizadorService {

    @Autowired
    private UtilizadorRepository utilizadorRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private AdminRepository adminRepository;

    // H. Registar novo utilizador (Cliente)
    @Transactional
    public ClienteDto registarCliente(String nome, String email, TipoSubscricao subscricao) {

        if (nome == null || nome.isBlank()) {
            throw new BusinessRuleException("O nome do cliente não pode ser vazio.");
        }

        if (email == null || email.isBlank()) {
            throw new BusinessRuleException("O email do cliente não pode ser vazio.");
        }

        if (subscricao == null) {
            throw new BusinessRuleException("O tipo de subscrição não pode ser nulo.");
        }

        utilizadorRepository.findByEmail(email).ifPresent(u -> {
            throw new BusinessRuleException("Já existe um utilizador com o email '" + email + "'.");
        });

        Cliente cliente = new Cliente(nome, email, subscricao);
        Cliente saved = clienteRepository.save(cliente);

        return mapClienteToDto(saved);
    }

    // H. Registar novo administrador
    @Transactional
    public AdminDto registarAdmin(String nome, String email) {

        if (nome == null || nome.isBlank()) {
            throw new BusinessRuleException("O nome do admin não pode ser vazio.");
        }

        if (email == null || email.isBlank()) {
            throw new BusinessRuleException("O email do admin não pode ser vazio.");
        }

        utilizadorRepository.findByEmail(email).ifPresent(u -> {
            throw new BusinessRuleException("Já existe um utilizador com o email '" + email + "'.");
        });

        Admin admin = new Admin(nome, email);
        Admin saved = adminRepository.save(admin);

        return mapAdminToDto(saved);
    }

    // I. Listar todos os utilizadores (clientes e admins)
    @Transactional(readOnly = true)
    public List<Object> listarTodosUtilizadores() {
        List<Utilizador> utilizadores = utilizadorRepository.findAll();
        // Forçar o carregamento das coleções lazy dentro da transação
        utilizadores.forEach(u -> {
            if (u instanceof Cliente) {
                ((Cliente) u).getViagens().size();
            } else if (u instanceof Admin) {
                ((Admin) u).getManutencoes().size();
            }
        });
        return utilizadores.stream()
                .map(u -> {
                    if (u instanceof Cliente) {
                        return mapClienteToDto((Cliente) u);
                    } else if (u instanceof Admin) {
                        return mapAdminToDto((Admin) u);
                    }
                    return null;
                })
                .collect(Collectors.toList());
    }

    // I. Listar apenas clientes
    @Transactional(readOnly = true)
    public List<ClienteDto> listarClientes() {
        List<Cliente> clientes = clienteRepository.findAll();
        // Forçar o carregamento das viagens dentro da transação
        clientes.forEach(cliente -> cliente.getViagens().size());
        return clientes.stream()
                .map(this::mapClienteToDto)
                .collect(Collectors.toList());
    }

    // I. Listar apenas admins
    @Transactional(readOnly = true)
    public List<AdminDto> listarAdmins() {
        List<Admin> admins = adminRepository.findAll();
        // Forçar o carregamento das manutenções dentro da transação
        admins.forEach(admin -> admin.getManutencoes().size());
        return admins.stream()
                .map(this::mapAdminToDto)
                .collect(Collectors.toList());
    }

    // J. Obter detalhes de um cliente (com histórico de viagens)
    @Transactional(readOnly = true)
    public ClienteDto getClienteById(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new UtilizadorNotFoundException(id));
        // Forçar o carregamento das viagens
        cliente.getViagens().size();
        return mapClienteToDto(cliente);
    }

    // J. Obter detalhes de um admin
    @Transactional(readOnly = true)
    public AdminDto getAdminById(Long id) {
        Admin admin = adminRepository.findById(id)
                .orElseThrow(() -> new UtilizadorNotFoundException(id));
        // Forçar o carregamento das manutenções
        admin.getManutencoes().size();
        return mapAdminToDto(admin);
    }

    // Login de cliente por email (mock - qualquer password é aceite)
    @Transactional(readOnly = true)
    public ClienteDto loginCliente(String email) {
        if (email == null || email.isBlank()) {
            throw new BusinessRuleException("O email não pode ser vazio.");
        }

        Utilizador utilizador = utilizadorRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessRuleException("Email não encontrado ou não é um cliente."));

        // Verificar se é um cliente (não admin)
        if (!(utilizador instanceof Cliente)) {
            throw new BusinessRuleException("Este email pertence a um administrador. Apenas clientes podem fazer login aqui.");
        }

        Cliente cliente = (Cliente) utilizador;
        // Forçar o carregamento das viagens
        cliente.getViagens().size();
        return mapClienteToDto(cliente);
    }

    // Metodo auxiliar para obter um cliente pela entidade
    public Cliente getClienteEntityById(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new UtilizadorNotFoundException(id));
    }

    // Métodos de mapeamento
    private ClienteDto mapClienteToDto(Cliente c) {
        List<Long> viagensIds = c.getViagens().stream()
                .map(Viagem::getId)
                .collect(Collectors.toList());

        return new ClienteDto(
                c.getId(),
                c.getNome(),
                c.getEmail(),
                c.getSubscricao(),
                viagensIds
        );
    }

    private AdminDto mapAdminToDto(Admin a) {
        List<Long> manutencoesIds = a.getManutencoes().stream()
                .map(Manutencao::getId)
                .collect(Collectors.toList());

        return new AdminDto(
                a.getId(),
                a.getNome(),
                a.getEmail(),
                manutencoesIds
        );
    }
}
