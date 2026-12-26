package one.digitalinnovation.desafio_padroes_projeto_spring.services;

import java.util.List;

import one.digitalinnovation.desafio_padroes_projeto_spring.models.Cliente;

public interface ClienteService {

    List<Cliente> findAll();

    Cliente findById(Long id);

    Cliente save(Cliente cliente);

    Cliente update(Long id, Cliente cliente);

    void deleteById(Long id);

    List<Cliente> findByNome(String nome);

    Cliente findByCpf(String cpf);
}
