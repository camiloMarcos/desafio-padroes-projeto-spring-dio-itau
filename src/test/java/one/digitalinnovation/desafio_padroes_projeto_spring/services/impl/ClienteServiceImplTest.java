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

import one.digitalinnovation.desafio_padroes_projeto_spring.models.Cliente;
import one.digitalinnovation.desafio_padroes_projeto_spring.models.Endereco;
import one.digitalinnovation.desafio_padroes_projeto_spring.repositories.ClienteRepository;
import one.digitalinnovation.desafio_padroes_projeto_spring.repositories.EnderecoRepository;
import one.digitalinnovation.desafio_padroes_projeto_spring.services.ViaCepService;

@ExtendWith(MockitoExtension.class)
class ClienteServiceImplTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private EnderecoRepository enderecoRepository;

    @Mock
    private ViaCepService viaCepService;

    @InjectMocks
    private ClienteServiceImpl clienteService;

    @Test
    void saveRejectsClientWithoutAddressOrCep() {
        Cliente cliente = new Cliente();
        cliente.setCpf("123");
        when(clienteRepository.existsByCpf("123")).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> clienteService.save(cliente));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(viaCepService);
    }

    @Test
    void saveFetchesAndPersistsAddressWhenCepIsNotFound() {
        String cep = "01001-000";
        String cepNormalizado = "01001000";
        Cliente cliente = new Cliente();
        cliente.setCpf("529.982.247-25");
        Endereco enderecoInformado = new Endereco();
        enderecoInformado.setCep(cep);
        cliente.setEndereco(enderecoInformado);

        Endereco enderecoViaCep = new Endereco();
        enderecoViaCep.setCep(cep);

        when(clienteRepository.existsByCpf("52998224725")).thenReturn(false);
        when(enderecoRepository.findByCep(cepNormalizado)).thenReturn(Optional.empty());
        when(enderecoRepository.findByCep(cep)).thenReturn(Optional.empty());
        when(viaCepService.consultarCep(cepNormalizado)).thenReturn(enderecoViaCep);
        when(enderecoRepository.save(enderecoViaCep)).thenReturn(enderecoViaCep);
        when(clienteRepository.save(cliente)).thenReturn(cliente);

        Cliente resultado = clienteService.save(cliente);

        assertEquals("52998224725", resultado.getCpf());
        assertSame(enderecoViaCep, resultado.getEndereco());
        assertEquals(cepNormalizado, resultado.getEndereco().getCep());
        verify(enderecoRepository).save(enderecoViaCep);
        verify(clienteRepository).save(cliente);
    }

    @Test
    void saveNormalizesCpfBeforeCheckingForDuplicates() {
        Cliente cliente = new Cliente();
        cliente.setCpf("529.982.247-25");
        when(clienteRepository.existsByCpf("52998224725")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> clienteService.save(cliente));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("52998224725", cliente.getCpf());
        verifyNoInteractions(enderecoRepository, viaCepService);
    }

    @Test
    void saveReusesAddressWithEquivalentCepAndKeepsClientNumber() {
        String cep = "01001-000";
        String cepNormalizado = "01001000";
        Cliente cliente = new Cliente();
        cliente.setCpf("123");
        cliente.setNumero("150");
        Endereco enderecoInformado = new Endereco();
        enderecoInformado.setCep(cep);
        cliente.setEndereco(enderecoInformado);

        Endereco enderecoExistente = new Endereco();
        enderecoExistente.setCep(cepNormalizado);

        when(clienteRepository.existsByCpf("123")).thenReturn(false);
        when(enderecoRepository.findByCep(cepNormalizado)).thenReturn(Optional.of(enderecoExistente));
        when(clienteRepository.save(cliente)).thenReturn(cliente);

        Cliente resultado = clienteService.save(cliente);

        assertSame(enderecoExistente, resultado.getEndereco());
        assertEquals("150", resultado.getNumero());
        verifyNoInteractions(viaCepService);
    }

    @Test
    void saveRejectsCepNotFoundByViaCepWithoutPersistingAddressOrClient() {
        String cep = "00000000";
        Cliente cliente = new Cliente();
        cliente.setCpf("123");
        Endereco enderecoInformado = new Endereco();
        enderecoInformado.setCep(cep);
        cliente.setEndereco(enderecoInformado);

        when(clienteRepository.existsByCpf("123")).thenReturn(false);
        when(enderecoRepository.findByCep(cep)).thenReturn(Optional.empty());
        when(viaCepService.consultarCep(cep)).thenReturn(new Endereco());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> clienteService.save(cliente));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(enderecoRepository, never()).save(any(Endereco.class));
        verify(clienteRepository, never()).save(any(Cliente.class));
    }

    @Test
    void updateReusesAddressAlreadyFoundByCep() {
        Long id = 1L;
        String cep = "01001-000";
        String cepNormalizado = "01001000";
        Cliente existente = new Cliente();
        Endereco enderecoExistente = new Endereco();
        enderecoExistente.setCep(cep);
        existente.setEndereco(enderecoExistente);

        Cliente dadosAtualizados = new Cliente();
        dadosAtualizados.setCpf("529.982.247-25");
        dadosAtualizados.setNumero("250");
        Endereco enderecoInformado = new Endereco();
        enderecoInformado.setCep(cep);
        dadosAtualizados.setEndereco(enderecoInformado);

        when(clienteRepository.findById(id)).thenReturn(Optional.of(existente));
        when(clienteRepository.existsByCpfAndIdNot("52998224725", id)).thenReturn(false);
        when(enderecoRepository.findByCep(cepNormalizado)).thenReturn(Optional.empty());
        when(enderecoRepository.findByCep(cep)).thenReturn(Optional.of(enderecoExistente));
        when(clienteRepository.save(existente)).thenReturn(existente);

        Cliente resultado = clienteService.update(id, dadosAtualizados);

        assertEquals("52998224725", resultado.getCpf());
        assertSame(enderecoExistente, resultado.getEndereco());
        assertEquals("250", resultado.getNumero());
        verifyNoInteractions(viaCepService);
    }

    @Test
    void findByNomeReturnsAllMatchingClients() {
        List<Cliente> clientes = List.of(new Cliente(), new Cliente());
        when(clienteRepository.findByNomeIgnoreCaseContaining("ana")).thenReturn(clientes);

        List<Cliente> resultado = clienteService.findByNome("ana");

        assertSame(clientes, resultado);
    }

    @Test
    void findByNomeReturnsEmptyListWhenThereAreNoMatches() {
        when(clienteRepository.findByNomeIgnoreCaseContaining("inexistente")).thenReturn(List.of());

        List<Cliente> resultado = clienteService.findByNome("inexistente");

        assertEquals(List.of(), resultado);
    }

    @Test
    void findByCpfNormalizesFormattedCpfBeforeSearching() {
        Cliente cliente = new Cliente();
        when(clienteRepository.findByCpf("52998224725")).thenReturn(Optional.of(cliente));

        assertSame(cliente, clienteService.findByCpf("529.982.247-25"));
    }
}
