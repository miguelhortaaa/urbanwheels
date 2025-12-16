package pt.ul.fc.css.urbanwheels.config;

import java.time.LocalDateTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import pt.ul.fc.css.urbanwheels.entities.Admin;
import pt.ul.fc.css.urbanwheels.entities.Bicicleta;
import pt.ul.fc.css.urbanwheels.entities.Cliente;
import pt.ul.fc.css.urbanwheels.entities.Estacao;
import pt.ul.fc.css.urbanwheels.entities.Viagem;
import pt.ul.fc.css.urbanwheels.enums.EstadoBicicleta;
import pt.ul.fc.css.urbanwheels.enums.TipoSubscricao;
import pt.ul.fc.css.urbanwheels.repository.AdminRepository;
import pt.ul.fc.css.urbanwheels.repository.BicicletaRepository;
import pt.ul.fc.css.urbanwheels.repository.ClienteRepository;
import pt.ul.fc.css.urbanwheels.repository.EstacaoRepository;
import pt.ul.fc.css.urbanwheels.repository.ViagemRepository;

@Configuration
public class BootStrapData {

 @Bean
 CommandLineRunner seed(
   EstacaoRepository estacaoRepo,
   BicicletaRepository bicicletaRepo,
   ClienteRepository clienteRepo,
   AdminRepository adminRepo,
   ViagemRepository viagemRepo
 ) {
  return args -> {
   
        
        Estacao e1 = null;
        Estacao e2 = null;
        Bicicleta b1 = null;
        Bicicleta b2 = null;
        Cliente c1 = null;
        Cliente c2 = null;
        
  if (estacaoRepo.count() == 0) {
      
      e1 = estacaoRepo.save(new Estacao("Lisboa", 10.000000, 10.000000, 5, null));
      e2 = estacaoRepo.save(new Estacao("Porto", 20.000000, 20.000000, 4, null));
  } else {
            
             if (estacaoRepo.count() >= 2) {
                 e1 = estacaoRepo.findAll().get(0);
                 e2 = estacaoRepo.findAll().get(1);
             }
  }

  if (bicicletaRepo.count() == 0) {
      
      Estacao estacaoCampoGrande = e1 != null ? e1 : estacaoRepo.findByNome("Campo Grande").orElseThrow();
      Estacao estacaoAlameda = e2 != null ? e2 : estacaoRepo.findByNome("Alameda").orElseThrow();
      
      
      b1 = bicicletaRepo.save(new Bicicleta("Btx200", EstadoBicicleta.DISPONIVEL, estacaoCampoGrande, null));
      b2 = bicicletaRepo.save(new Bicicleta("Btx201", EstadoBicicleta.DISPONIVEL, estacaoCampoGrande, null));
      bicicletaRepo.save(new Bicicleta("DecathlonV3", EstadoBicicleta.EM_MANUTENCAO, estacaoAlameda, null));
  } else {
            
             if (bicicletaRepo.count() >= 2) {
                 b1 = bicicletaRepo.findAll().get(0);
                 b2 = bicicletaRepo.findAll().get(1);
             }
  }

  if (adminRepo.count() == 0){ 
      adminRepo.save(new Admin("Admin", "admin1@urbanwheels.pt"));
      adminRepo.save(new Admin("Admin2", "admin2@urbanwheels.pt"));
  }
    
  if (clienteRepo.count() == 0) {
      
      c1 = clienteRepo.save(new Cliente("Amilcar", "amilcar@email", TipoSubscricao.ANUAL));
      c2 = clienteRepo.save(new Cliente("Jose", "jose@email", TipoSubscricao.OCASIONAL));
  } else {
             
             if (clienteRepo.count() >= 2) {
                 c1 = clienteRepo.findAll().get(0);
                 c2 = clienteRepo.findAll().get(1);
             }
  }
    
  
       if (c1 == null || c2 == null || b1 == null || b2 == null || e1 == null || e2 == null) {
           
           System.err.println("ERRO: Falha ao obter referências de entidades para criar Viagens. O Seeding pode estar incompleto.");
           return; 
       }
    
  if (viagemRepo.count() == 0) {
            
            

            // Viagem em curso
            Viagem v1 = new Viagem(
                LocalDateTime.now().minusMinutes(20),
                c1,
                b1,
                e1
            );

            // Viagem terminada
            Viagem v2 = new Viagem(
                LocalDateTime.now().minusHours(1),
                c2,
                b2,
                e1
            );
            v2.setFimViagem(LocalDateTime.now().minusMinutes(10));
            v2.setEstacaoDestino(e2);

            viagemRepo.save(v1);
            viagemRepo.save(v2);
        }
  };
 }
}