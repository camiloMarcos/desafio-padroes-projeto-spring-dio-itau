package one.digitalinnovation.desafio_padroes_projeto_spring.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import one.digitalinnovation.desafio_padroes_projeto_spring.models.Endereco;
import one.digitalinnovation.desafio_padroes_projeto_spring.models.Prestador;
import one.digitalinnovation.desafio_padroes_projeto_spring.repositories.EnderecoRepository;
import one.digitalinnovation.desafio_padroes_projeto_spring.repositories.PrestadorRepository;
import one.digitalinnovation.desafio_padroes_projeto_spring.services.ViaCepService;

@ExtendWith(MockitoExtension.class)
class PrestadorServiceImplTest {

    @Mock
    private PrestadorRepository prestadorRepository;

    @Mock
    private EnderecoRepository enderecoRepository;

    @Mock
    private ViaCepService viaCepService;

    @InjectMocks
    private PrestadorServiceImpl prestadorService;

    @Test
    void findAllReturnsRepositoryResults() {
        List<Prestador> prestadores = List.of(prestador("52998224725", "01001000"));
        when(prestadorRepository.findAll()).thenReturn(prestadores);

        assertSame(prestadores, prestadorService.findAll());
    }

    @Test
    void findByIdReturnsPrestadorWhenItExists() {
        Prestador prestador = prestador("52998224725", "01001000");
        when(prestadorRepository.findById(1L)).thenReturn(Optional.of(prestador));

        assertSame(prestador, prestadorService.findById(1L));
    }

    @Test
    void findByIdReturnsNotFoundWhenPrestadorDoesNotExist() {
        when(prestadorRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> prestadorService.findById(99L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void saveRejectsNullPrestador() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> prestadorService.save(null));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(prestadorRepository, enderecoRepository, viaCepService);
    }

    @Test
    void saveRejectsMissingCpf() {
        Prestador prestador = prestador(null, "01001000");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> prestadorService.save(prestador));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(prestadorRepository, enderecoRepository, viaCepService);
    }

    @Test
    void saveReturnsConflictWhenCpfAlreadyExistsRegardlessOfPunctuation() {
        Prestador prestador = prestador("529.982.247-25", "01001000");
        when(prestadorRepository.existsByCpf("52998224725")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> prestadorService.save(prestador));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("52998224725", prestador.getCpf());
        verifyNoInteractions(enderecoRepository, viaCepService);
        verify(prestadorRepository, never()).save(any(Prestador.class));
    }

    @Test
    void saveNormalizesCpfAndReusesExistingAddress() {
        Prestador prestador = prestador("529.982.247-25", "01001-000");
        Endereco enderecoExistente = endereco("01001000");
        when(prestadorRepository.existsByCpf("52998224725")).thenReturn(false);
        when(enderecoRepository.findByCep("01001000")).thenReturn(Optional.of(enderecoExistente));
        when(prestadorRepository.save(prestador)).thenReturn(prestador);

        Prestador resultado = prestadorService.save(prestador);

        assertSame(prestador, resultado);
        assertEquals("52998224725", resultado.getCpf());
        assertSame(enderecoExistente, resultado.getEndereco());
        verify(prestadorRepository).save(prestador);
        verifyNoInteractions(viaCepService);
    }

    @Test
    void saveFetchesAndPersistsAddressFromViaCep() {
        Prestador prestador = prestador("52998224725", "01001-000");
        Endereco enderecoViaCep = endereco("01001-000");
        when(prestadorRepository.existsByCpf("52998224725")).thenReturn(false);
        when(enderecoRepository.findByCep("01001000")).thenReturn(Optional.empty());
        when(enderecoRepository.findByCep("01001-000")).thenReturn(Optional.empty());
        when(viaCepService.consultarCep("01001000")).thenReturn(enderecoViaCep);
        when(enderecoRepository.save(enderecoViaCep)).thenReturn(enderecoViaCep);
        when(prestadorRepository.save(prestador)).thenReturn(prestador);

        Prestador resultado = prestadorService.save(prestador);

        assertSame(enderecoViaCep, resultado.getEndereco());
        assertEquals("01001000", resultado.getEndereco().getCep());
        verify(enderecoRepository).save(enderecoViaCep);
        verify(prestadorRepository).save(prestador);
    }

    @Test
    void saveReturnsNotFoundWhenViaCepDoesNotRecognizeCep() {
        Prestador prestador = prestador("52998224725", "00000000");
        when(prestadorRepository.existsByCpf("52998224725")).thenReturn(false);
        when(enderecoRepository.findByCep("00000000")).thenReturn(Optional.empty());
        when(enderecoRepository.findByCep("00000-000")).thenReturn(Optional.empty());
        when(viaCepService.consultarCep("00000000")).thenReturn(null);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> prestadorService.save(prestador));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(prestadorRepository, never()).save(any(Prestador.class));
        verify(enderecoRepository, never()).save(any(Endereco.class));
    }

    @Test
    void saveRejectsMalformedCep() {
        Prestador prestador = prestador("52998224725", "12AB");
        when(prestadorRepository.existsByCpf("52998224725")).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> prestadorService.save(prestador));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(enderecoRepository, viaCepService);
        verify(prestadorRepository, never()).save(any(Prestador.class));
    }

    @Test
    void updateReturnsNotFoundWhenPrestadorDoesNotExist() {
        when(prestadorRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> prestadorService.update(99L, prestador("52998224725", "01001000")));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(prestadorRepository, never()).save(any(Prestador.class));
    }

    @Test
    void updateReturnsConflictWhenCpfBelongsToAnotherPrestador() {
        when(prestadorRepository.findById(1L)).thenReturn(Optional.of(prestador("11111111111", "01001000")));
        when(prestadorRepository.existsByCpfAndIdNot("52998224725", 1L)).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> prestadorService.update(1L, prestador("529.982.247-25", "01001000")));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verifyNoInteractions(enderecoRepository, viaCepService);
        verify(prestadorRepository, never()).save(any(Prestador.class));
    }

    @Test
    void updateNormalizesCpfAndPreservesPrestadorId() {
        Prestador existente = prestador("11111111111", "01001000");
        existente.setId(1L);
        Prestador dadosAtualizados = prestador("529.982.247-25", "01001000");
        Endereco enderecoExistente = endereco("01001000");

        when(prestadorRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(prestadorRepository.existsByCpfAndIdNot("52998224725", 1L)).thenReturn(false);
        when(enderecoRepository.findByCep("01001000")).thenReturn(Optional.of(enderecoExistente));
        when(prestadorRepository.save(existente)).thenReturn(existente);

        Prestador resultado = prestadorService.update(1L, dadosAtualizados);

        assertSame(existente, resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("52998224725", resultado.getCpf());
        assertSame(enderecoExistente, resultado.getEndereco());
        verify(prestadorRepository).save(existente);
        verifyNoInteractions(viaCepService);
    }

    @Test
    void deleteRemovesExistingPrestador() {
        when(prestadorRepository.findById(1L))
                .thenReturn(Optional.of(prestador("52998224725", "01001000")));

        prestadorService.delete(1L);

        verify(prestadorRepository).deleteById(1L);
    }

    @Test
    void deleteReturnsNotFoundWhenPrestadorDoesNotExist() {
        when(prestadorRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> prestadorService.delete(99L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(prestadorRepository, never()).deleteById(99L);
    }

    @Test
    void findByCpfNormalizesFormattedCpf() {
        Prestador prestador = prestador("52998224725", "01001000");
        when(prestadorRepository.findByCpf("52998224725")).thenReturn(prestador);

        assertSame(prestador, prestadorService.findByCpf("529.982.247-25"));
    }

    @Test
    void findByCpfReturnsBadRequestWhenCpfIsBlank() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> prestadorService.findByCpf(" "));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(prestadorRepository);
    }

    @Test
    void findByCpfReturnsNotFoundWhenPrestadorDoesNotExist() {
        when(prestadorRepository.findByCpf("52998224725")).thenReturn(null);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> prestadorService.findByCpf("529.982.247-25"));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void findByNomeReturnsAllMatchingPrestadores() {
        List<Prestador> prestadores = List.of(
                prestador("52998224725", "01001000"),
                prestador("11111111111", "01001000"));
        when(prestadorRepository.findByNomeIgnoreCaseContaining("ana")).thenReturn(prestadores);

        assertSame(prestadores, prestadorService.findByNomeIgnoreCaseContaining("ana"));
    }

    private Prestador prestador(String cpf, String cep) {
        Prestador prestador = new Prestador();
        prestador.setNome("Carlos Souza");
        prestador.setCpf(cpf);
        prestador.setProfissao("Eletricista");
        prestador.setEndereco(endereco(cep));
        return prestador;
    }

    private Endereco endereco(String cep) {
        Endereco endereco = new Endereco();
        endereco.setCep(cep);
        return endereco;
    }
}
