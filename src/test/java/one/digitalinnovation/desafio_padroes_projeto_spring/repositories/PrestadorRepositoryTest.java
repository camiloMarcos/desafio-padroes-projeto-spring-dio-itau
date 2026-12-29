package one.digitalinnovation.desafio_padroes_projeto_spring.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import one.digitalinnovation.desafio_padroes_projeto_spring.models.Prestador;

@DataJpaTest
class PrestadorRepositoryTest {

    @Autowired
    private PrestadorRepository prestadorRepository;

    @Test
    void findsPrestadorByCpf() {
        Prestador prestador = prestador("52998224725", "Carlos Souza");
        prestadorRepository.saveAndFlush(prestador);

        assertEquals(prestador, prestadorRepository.findByCpf("52998224725"));
    }

    @Test
    void findsPrestadoresByPartialNameIgnoringCase() {
        Prestador prestador = prestador("52998224725", "Carlos Souza");
        prestadorRepository.saveAndFlush(prestador);

        List<Prestador> resultado = prestadorRepository.findByNomeIgnoreCaseContaining("CARLOS");

        assertEquals(List.of(prestador), resultado);
    }

    @Test
    void checksCpfExistenceAndExcludesCurrentId() {
        Prestador prestador = prestador("52998224725", "Carlos Souza");
        prestadorRepository.saveAndFlush(prestador);

        assertTrue(prestadorRepository.existsByCpf("52998224725"));
        assertFalse(prestadorRepository.existsByCpfAndIdNot("52998224725", prestador.getId()));
        assertTrue(prestadorRepository.existsByCpfAndIdNot("52998224725", -1L));
    }

    @Test
    void enforcesUniqueCpf() {
        prestadorRepository.saveAndFlush(prestador("52998224725", "Carlos Souza"));

        assertThrows(
                DataIntegrityViolationException.class,
                () -> prestadorRepository.saveAndFlush(prestador("52998224725", "Carlos Silva")));
    }

    private Prestador prestador(String cpf, String nome) {
        Prestador prestador = new Prestador();
        prestador.setCpf(cpf);
        prestador.setNome(nome);
        return prestador;
    }
}
