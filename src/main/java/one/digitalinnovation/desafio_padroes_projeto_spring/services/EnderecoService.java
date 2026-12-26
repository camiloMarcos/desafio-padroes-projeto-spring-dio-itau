package one.digitalinnovation.desafio_padroes_projeto_spring.services;

import java.util.List;

import one.digitalinnovation.desafio_padroes_projeto_spring.models.Endereco;



public interface EnderecoService {

    List<Endereco> findAll();
    
    Endereco findById(Long id);

    Endereco save(Endereco endereco);

    Endereco update(Long id, Endereco endereco);

    void deleteById(Long id);

    List<Endereco> findByCep(String cep);

    List<Endereco> findAllByCep(String cep);


}
