package one.digitalinnovation.desafio_padroes_projeto_spring.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import one.digitalinnovation.desafio_padroes_projeto_spring.models.Endereco;

@DataJpaTest
class EnderecoRepositoryTest {

    @Autowired
    private EnderecoRepository enderecoRepository;

    @Test
    void findsAddressByCep() {
        Endereco endereco = endereco("01001000");
        enderecoRepository.saveAndFlush(endereco);

        assertTrue(enderecoRepository.findByCep("01001000").isPresent());
        assertEquals(endereco, enderecoRepository.findAllByCep("01001000").get(0));
    }

    @Test
    void allowsOnlyOneAddressWithEachExactCep() {
        enderecoRepository.saveAndFlush(endereco("01001000"));

        assertThrows(
                DataIntegrityViolationException.class,
                () -> enderecoRepository.saveAndFlush(endereco("01001000")));
    }

    private Endereco endereco(String cep) {
        Endereco endereco = new Endereco();
        endereco.setCep(cep);
        return endereco;
    }
}
