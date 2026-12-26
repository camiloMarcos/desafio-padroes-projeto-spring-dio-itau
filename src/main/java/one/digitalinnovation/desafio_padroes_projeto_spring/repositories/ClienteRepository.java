package one.digitalinnovation.desafio_padroes_projeto_spring.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import one.digitalinnovation.desafio_padroes_projeto_spring.models.Cliente;


@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    // Busca clientes cujos nomes contenham o texto, sem diferenciar maiúsculas e minúsculas.
    List<Cliente> findByNomeIgnoreCaseContaining(String nome);


    // método para buscar por cpf.
    public Optional<Cliente> findByCpf(String cpf);


    // método para verificar se o cpf informado já existe.
    boolean existsByCpf(String cpf);

    
    // Verifica se o CPF informado já existe em outro cliente, ignorando o registro do ID especificado. UPDATE
    boolean existsByCpfAndIdNot(String cpf, Long id);
}