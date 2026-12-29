package one.digitalinnovation.desafio_padroes_projeto_spring.services;

import java.util.List;

import one.digitalinnovation.desafio_padroes_projeto_spring.models.Prestador;

public interface PrestadorService {

    List<Prestador> findAll();
    
    Prestador findById(Long id);
    
    Prestador save(Prestador prestador);

    Prestador update(Long id, Prestador prestador);
    
    void delete(Long id);

    Prestador findByCpf(String cpf);

    List<Prestador> findByNomeIgnoreCaseContaining(String nome);


}
