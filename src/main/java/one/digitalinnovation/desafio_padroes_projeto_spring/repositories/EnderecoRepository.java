package one.digitalinnovation.desafio_padroes_projeto_spring.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import one.digitalinnovation.desafio_padroes_projeto_spring.models.Endereco;

import java.util.Optional;

@Repository
public interface EnderecoRepository extends JpaRepository<Endereco, Long> {

    public Optional<Endereco> findByCep(String cep);

    public List<Endereco> findAllByCep(String cep);


}
