package one.digitalinnovation.desafio_padroes_projeto_spring.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import one.digitalinnovation.desafio_padroes_projeto_spring.models.Prestador;
import java.util.Optional;




public interface PrestadorRepository extends JpaRepository<Prestador, Long> {

    public Prestador findByCpf(String cpf);
    
    public List<Prestador> findByNomeIgnoreCaseContaining(String nome);

    public boolean existsByCpf(String cpf);


    // Verifica se o CPF informado já existe em outro prestador, ignorando o registro do ID especificado. UPDATE
    public boolean existsByCpfAndIdNot(String cpf, Long id);

}
