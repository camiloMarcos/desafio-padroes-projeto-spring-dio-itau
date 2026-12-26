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
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import one.digitalinnovation.desafio_padroes_projeto_spring.models.Endereco;
import one.digitalinnovation.desafio_padroes_projeto_spring.repositories.EnderecoRepository;
import one.digitalinnovation.desafio_padroes_projeto_spring.services.ViaCepService;

@ExtendWith(MockitoExtension.class)
class EnderecoServiceImplTest {

    @Mock
    private EnderecoRepository enderecoRepository;

    @Mock
    private ViaCepService viaCepService;

    @InjectMocks
    private EnderecoServiceImpl enderecoService;

    @Test
    void findAllReturnsRepositoryResults() {
        List<Endereco> enderecos = List.of(endereco("01001000"));
        when(enderecoRepository.findAll()).thenReturn(enderecos);

        assertSame(enderecos, enderecoService.findAll());
    }

    @Test
    void findByIdReturnsAddressWhenItExists() {
        Endereco endereco = endereco("01001000");
        when(enderecoRepository.findById(1L)).thenReturn(Optional.of(endereco));

        assertSame(endereco, enderecoService.findById(1L));
    }

    @Test
    void findByIdReturnsNotFoundWhenAddressDoesNotExist() {
        when(enderecoRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enderecoService.findById(99L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void saveRejectsNullAddress() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enderecoService.save(null));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(enderecoRepository, viaCepService);
    }

    @Test
    void saveRejectsMissingCep() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enderecoService.save(new Endereco()));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(enderecoRepository, viaCepService);
    }

    @ParameterizedTest
    @MethodSource("invalidCeps")
    void saveRejectsMalformedCep(String cep) {
        Endereco endereco = endereco(cep);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enderecoService.save(endereco));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(enderecoRepository, viaCepService);
    }

    @Test
    void saveReusesAddressStoredWithoutHyphen() {
        Endereco informado = endereco("01001-000");
        Endereco existente = endereco("01001000");
        when(enderecoRepository.findAllByCep("01001000")).thenReturn(List.of(existente));
        when(enderecoRepository.findAllByCep("01001-000")).thenReturn(List.of());

        assertSame(existente, enderecoService.save(informado));

        verify(enderecoRepository, never()).save(any(Endereco.class));
        verifyNoInteractions(viaCepService);
    }

    @Test
    void saveReusesAddressStoredWithHyphen() {
        Endereco informado = endereco("01001000");
        Endereco existente = endereco("01001-000");
        when(enderecoRepository.findAllByCep("01001000")).thenReturn(List.of());
        when(enderecoRepository.findAllByCep("01001-000")).thenReturn(List.of(existente));

        assertSame(existente, enderecoService.save(informado));

        verify(enderecoRepository, never()).save(any(Endereco.class));
        verifyNoInteractions(viaCepService);
    }

    @Test
    void saveConsultsViaCepAndPersistsItsAddressWithNormalizedCep() {
        Endereco informado = endereco("01001-000");
        Endereco retornoViaCep = endereco("01001-000");
        retornoViaCep.setLogradouro("Praça da Sé");
        when(enderecoRepository.findAllByCep("01001000")).thenReturn(List.of());
        when(enderecoRepository.findAllByCep("01001-000")).thenReturn(List.of());
        when(viaCepService.consultarCep("01001000")).thenReturn(retornoViaCep);
        when(enderecoRepository.save(retornoViaCep)).thenReturn(retornoViaCep);

        Endereco resultado = enderecoService.save(informado);

        assertSame(retornoViaCep, resultado);
        assertEquals("01001000", resultado.getCep());
        assertEquals("Praça da Sé", resultado.getLogradouro());
        verify(enderecoRepository).save(retornoViaCep);
    }

    @Test
    void saveReturnsNotFoundWhenViaCepReturnsNull() {
        stubAddressNotFound("00000000", null);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enderecoService.save(endereco("00000000")));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(enderecoRepository, never()).save(any(Endereco.class));
    }

    @Test
    void saveReturnsNotFoundWhenViaCepReturnsAddressWithoutCep() {
        stubAddressNotFound("00000000", new Endereco());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enderecoService.save(endereco("00000000")));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(enderecoRepository, never()).save(any(Endereco.class));
    }

    @Test
    void saveReturnsNotFoundWhenViaCepReturnsBlankCep() {
        Endereco retornoViaCep = endereco(" ");
        stubAddressNotFound("00000000", retornoViaCep);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enderecoService.save(endereco("00000000")));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(enderecoRepository, never()).save(any(Endereco.class));
    }

    @Test
    void updateRejectsNullAddress() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enderecoService.update(1L, null));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(enderecoRepository);
    }

    @Test
    void updateReturnsNotFoundWhenIdDoesNotExist() {
        when(enderecoRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enderecoService.update(99L, endereco("01001000")));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(enderecoRepository, never()).save(any(Endereco.class));
    }

    @Test
    void updateRejectsMissingCep() {
        when(enderecoRepository.findById(1L)).thenReturn(Optional.of(endereco("01001000")));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enderecoService.update(1L, new Endereco()));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(enderecoRepository, never()).save(any(Endereco.class));
    }

    @ParameterizedTest
    @MethodSource("invalidCeps")
    void updateRejectsMalformedCep(String cep) {
        when(enderecoRepository.findById(1L)).thenReturn(Optional.of(endereco("01001000")));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enderecoService.update(1L, endereco(cep)));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(enderecoRepository, never()).save(any(Endereco.class));
    }

    @Test
    void updateRejectsCepAlreadyUsedByAnotherAddress() {
        Endereco existente = endereco("52020190");
        when(enderecoRepository.findById(6L)).thenReturn(Optional.of(existente));
        when(enderecoRepository.findAllByCep("01310100")).thenReturn(List.of());
        when(enderecoRepository.findAllByCep("01310-100")).thenReturn(List.of(endereco("01310-100")));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enderecoService.update(6L, endereco("01310-100")));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(enderecoRepository, never()).save(any(Endereco.class));
        verifyNoInteractions(viaCepService);
    }

    @Test
    void updateRefreshesAddressFromViaCepWhenCepIsUnchanged() {
        Endereco existente = endereco("52020-190");
        existente.setId(6L);
        existente.setLogradouro("Logradouro antigo");
        Endereco dadosAtualizados = endereco("52020190");
        Endereco enderecoViaCep = endereco("52020-190");
        preencherEndereco(enderecoViaCep);
        when(enderecoRepository.findById(6L)).thenReturn(Optional.of(existente));
        when(viaCepService.consultarCep("52020190")).thenReturn(enderecoViaCep);
        when(enderecoRepository.save(existente)).thenReturn(existente);

        Endereco resultado = enderecoService.update(6L, dadosAtualizados);

        assertSame(existente, resultado);
        assertEquals(6L, existente.getId());
        assertEquals("52020190", existente.getCep());
        assertEquals(enderecoViaCep.getLogradouro(), existente.getLogradouro());
        assertEquals(enderecoViaCep.getComplemento(), existente.getComplemento());
        assertEquals(enderecoViaCep.getUnidade(), existente.getUnidade());
        assertEquals(enderecoViaCep.getBairro(), existente.getBairro());
        assertEquals(enderecoViaCep.getLocalidade(), existente.getLocalidade());
        assertEquals(enderecoViaCep.getUf(), existente.getUf());
        assertEquals(enderecoViaCep.getEstado(), existente.getEstado());
        assertEquals(enderecoViaCep.getRegiao(), existente.getRegiao());
        assertEquals(enderecoViaCep.getIbge(), existente.getIbge());
        assertEquals(enderecoViaCep.getGia(), existente.getGia());
        assertEquals(enderecoViaCep.getDdd(), existente.getDdd());
        assertEquals(enderecoViaCep.getSiafi(), existente.getSiafi());
        verify(enderecoRepository, never()).findAllByCep(any(String.class));
        verify(viaCepService).consultarCep("52020190");
        verify(enderecoRepository).save(existente);
    }

    @Test
    void updateFetchesAndNormalizesUnusedCepBeforeSaving() {
        Endereco existente = endereco("52020190");
        existente.setId(6L);
        Endereco dadosAtualizados = endereco("50000-000");
        Endereco enderecoViaCep = endereco("50000-000");
        preencherEndereco(enderecoViaCep);
        when(enderecoRepository.findById(6L)).thenReturn(Optional.of(existente));
        when(enderecoRepository.findAllByCep("50000000")).thenReturn(List.of());
        when(enderecoRepository.findAllByCep("50000-000")).thenReturn(List.of());
        when(viaCepService.consultarCep("50000000")).thenReturn(enderecoViaCep);
        when(enderecoRepository.save(existente)).thenReturn(existente);

        Endereco resultado = enderecoService.update(6L, dadosAtualizados);

        assertSame(existente, resultado);
        assertEquals("50000000", existente.getCep());
        assertEquals(enderecoViaCep.getLogradouro(), existente.getLogradouro());
        verify(viaCepService).consultarCep("50000000");
        verify(enderecoRepository).save(existente);
    }

    @Test
    void updateReturnsNotFoundWhenViaCepDoesNotRecognizeNewCep() {
        Endereco existente = endereco("52020190");
        when(enderecoRepository.findById(6L)).thenReturn(Optional.of(existente));
        when(enderecoRepository.findAllByCep("00000000")).thenReturn(List.of());
        when(enderecoRepository.findAllByCep("00000-000")).thenReturn(List.of());
        when(viaCepService.consultarCep("00000000")).thenReturn(new Endereco());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enderecoService.update(6L, endereco("00000000")));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(enderecoRepository, never()).save(any(Endereco.class));
    }

    @Test
    void deleteByIdDeletesExistingAddress() {
        when(enderecoRepository.findById(1L)).thenReturn(Optional.of(endereco("01001000")));

        enderecoService.deleteById(1L);

        verify(enderecoRepository).deleteById(1L);
    }

    @Test
    void deleteByIdDoesNotDeleteWhenAddressDoesNotExist() {
        when(enderecoRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enderecoService.deleteById(99L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(enderecoRepository, never()).deleteById(any());
    }

    @Test
    void findByCepSearchesNormalizedAndFormattedValues() {
        Endereco semHifen = endereco("01001000");
        Endereco comHifen = endereco("01001-000");
        when(enderecoRepository.findAllByCep("01001000")).thenReturn(List.of(semHifen));
        when(enderecoRepository.findAllByCep("01001-000")).thenReturn(List.of(comHifen));

        assertEquals(List.of(semHifen, comHifen), enderecoService.findByCep("01001-000"));
    }

    @Test
    void findByCepReturnsEmptyListWhenNoAddressMatches() {
        when(enderecoRepository.findAllByCep("01001000")).thenReturn(List.of());
        when(enderecoRepository.findAllByCep("01001-000")).thenReturn(List.of());

        assertEquals(List.of(), enderecoService.findByCep("01001000"));
    }

    @Test
    void findByCepRejectsMalformedCep() {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enderecoService.findByCep("12AB"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(enderecoRepository);
    }

    @Test
    void findAllByCepDelegatesExactValueToRepository() {
        List<Endereco> enderecos = List.of(endereco("01001000"));
        when(enderecoRepository.findAllByCep("01001000")).thenReturn(enderecos);

        assertSame(enderecos, enderecoService.findAllByCep("01001000"));
    }

    private void stubAddressNotFound(String cep, Endereco retornoViaCep) {
        when(enderecoRepository.findAllByCep(cep)).thenReturn(List.of());
        when(enderecoRepository.findAllByCep(formatarCep(cep))).thenReturn(List.of());
        when(viaCepService.consultarCep(cep)).thenReturn(retornoViaCep);
    }

    private static Stream<String> invalidCeps() {
        return Stream.of("", " ", "12AB", "1234567", "123456789", "12 345678");
    }

    private Endereco endereco(String cep) {
        Endereco endereco = new Endereco();
        endereco.setCep(cep);
        return endereco;
    }

    private void preencherEndereco(Endereco endereco) {
        endereco.setLogradouro("Rua Teste");
        endereco.setComplemento("Apto 10");
        endereco.setUnidade("Unidade 1");
        endereco.setBairro("Centro");
        endereco.setLocalidade("Recife");
        endereco.setUf("PE");
        endereco.setEstado("Pernambuco");
        endereco.setRegiao("Nordeste");
        endereco.setIbge("2611606");
        endereco.setGia("1004");
        endereco.setDdd("81");
        endereco.setSiafi("2531");
    }

    private String formatarCep(String cep) {
        return cep.substring(0, 5) + "-" + cep.substring(5);
    }
}
