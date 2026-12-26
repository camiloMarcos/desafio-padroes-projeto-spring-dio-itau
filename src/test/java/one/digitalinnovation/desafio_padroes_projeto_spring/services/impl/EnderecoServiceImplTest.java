package one.digitalinnovation.desafio_padroes_projeto_spring.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
    void saveFetchesAddressFromViaCepAndPersistsItWithNormalizedCep() {
        Endereco enderecoInformado = new Endereco();
        enderecoInformado.setCep("01001-000");

        Endereco enderecoViaCep = new Endereco();
        enderecoViaCep.setCep("01001-000");
        enderecoViaCep.setLogradouro("Praça da Sé");

        when(enderecoRepository.findAllByCep("01001000")).thenReturn(List.of());
        when(enderecoRepository.findAllByCep("01001-000")).thenReturn(List.of());
        when(viaCepService.consultarCep("01001000")).thenReturn(enderecoViaCep);
        when(enderecoRepository.save(enderecoViaCep)).thenReturn(enderecoViaCep);

        Endereco resultado = enderecoService.save(enderecoInformado);

        assertEquals("01001000", resultado.getCep());
        assertEquals("Praça da Sé", resultado.getLogradouro());
        verify(enderecoRepository).save(enderecoViaCep);
    }

    @Test
    void saveReusesAddressAlreadyStoredWithHyphen() {
        Endereco endereco = new Endereco();
        endereco.setCep("01001000");
        Endereco enderecoExistente = new Endereco();
        enderecoExistente.setCep("01001-000");

        when(enderecoRepository.findAllByCep("01001000")).thenReturn(List.of());
        when(enderecoRepository.findAllByCep("01001-000")).thenReturn(List.of(enderecoExistente));

        Endereco resultado = enderecoService.save(endereco);

        assertEquals(enderecoExistente, resultado);
        verify(enderecoRepository, never()).save(any(Endereco.class));
        verifyNoInteractions(viaCepService);
    }

    @Test
    void saveReturnsNotFoundWhenViaCepDoesNotRecognizeCep() {
        Endereco endereco = new Endereco();
        endereco.setCep("00000000");

        when(enderecoRepository.findAllByCep("00000000")).thenReturn(List.of());
        when(enderecoRepository.findAllByCep("00000-000")).thenReturn(List.of());
        when(viaCepService.consultarCep("00000000")).thenReturn(new Endereco());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> enderecoService.save(endereco));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(enderecoRepository, never()).save(any(Endereco.class));
    }
}
