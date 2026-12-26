package one.digitalinnovation.desafio_padroes_projeto_spring.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import one.digitalinnovation.desafio_padroes_projeto_spring.config.ModelMapperConfig;
import one.digitalinnovation.desafio_padroes_projeto_spring.models.Endereco;
import one.digitalinnovation.desafio_padroes_projeto_spring.services.EnderecoService;

@WebMvcTest(EnderecoController.class)
@Import(ModelMapperConfig.class)
class EnderecoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EnderecoService enderecoService;

    @Test
    void getAllReturnsAddressList() throws Exception {
        Endereco endereco = endereco("01001000");
        endereco.setId(1L);
        endereco.setLogradouro("Praça da Sé");
        when(enderecoService.findAll()).thenReturn(List.of(endereco));

        mockMvc.perform(get("/enderecos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].cep").value("01001000"))
                .andExpect(jsonPath("$[0].logradouro").value("Praça da Sé"));
    }

    @Test
    void getByIdReturnsAddress() throws Exception {
        Endereco endereco = endereco("01001000");
        endereco.setId(1L);
        when(enderecoService.findById(1L)).thenReturn(endereco);

        mockMvc.perform(get("/enderecos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.cep").value("01001000"));
    }

    @Test
    void getByIdReturnsNotFoundWhenServiceCannotFindAddress() throws Exception {
        when(enderecoService.findById(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Endereço não encontrado"));

        mockMvc.perform(get("/enderecos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void postCreatesOrReusesAddressAndReturnsOk() throws Exception {
        Endereco salvo = endereco("01001000");
        salvo.setId(1L);
        salvo.setLogradouro("Praça da Sé");
        when(enderecoService.save(any(Endereco.class))).thenReturn(salvo);

        mockMvc.perform(post("/enderecos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cep":"01001-000"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.cep").value("01001000"))
                .andExpect(jsonPath("$.logradouro").value("Praça da Sé"));

        verify(enderecoService).save(any(Endereco.class));
    }

    @Test
    void postRejectsMalformedCepBeforeCallingService() throws Exception {
        mockMvc.perform(post("/enderecos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cep":"12AB"}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(enderecoService);
    }

    @Test
    void postReturnsNotFoundWhenCepIsNotRecognizedByViaCep() throws Exception {
        when(enderecoService.save(any(Endereco.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "CEP não encontrado"));

        mockMvc.perform(post("/enderecos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cep":"00000000"}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void putUpdatesAddressAndReturnsOk() throws Exception {
        Endereco atualizado = endereco("52020190");
        atualizado.setId(6L);
        atualizado.setComplemento("Atualizado");
        when(enderecoService.update(any(Long.class), any(Endereco.class))).thenReturn(atualizado);

        mockMvc.perform(put("/enderecos/6")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cep":"52020190"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(6))
                .andExpect(jsonPath("$.cep").value("52020190"))
                .andExpect(jsonPath("$.complemento").value("Atualizado"));

        verify(enderecoService).update(any(Long.class), any(Endereco.class));
    }

    @Test
    void putRejectsMissingCepBeforeCallingService() throws Exception {
        mockMvc.perform(put("/enderecos/6")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"logradouro":"Rua teste"}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(enderecoService);
    }

    @Test
    void putReturnsConflictWhenCepIsAlreadyUsed() throws Exception {
        when(enderecoService.update(any(Long.class), any(Endereco.class)))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.CONFLICT, "Já existe um endereço cadastrado com esse CEP"));

        mockMvc.perform(put("/enderecos/6")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cep":"01310100"}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void putReturnsNotFoundWhenViaCepDoesNotRecognizeCep() throws Exception {
        when(enderecoService.update(any(Long.class), any(Endereco.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "CEP não encontrado"));

        mockMvc.perform(put("/enderecos/6")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cep":"00000000"}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/enderecos/1"))
                .andExpect(status().isNoContent());

        verify(enderecoService).deleteById(1L);
    }

    @Test
    void deleteReturnsNotFoundWhenAddressDoesNotExist() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Endereço não encontrado"))
                .when(enderecoService).deleteById(99L);

        mockMvc.perform(delete("/enderecos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getByCepReturnsMatchingAddresses() throws Exception {
        Endereco endereco = endereco("01001000");
        endereco.setId(1L);
        when(enderecoService.findByCep("01001000")).thenReturn(List.of(endereco));

        mockMvc.perform(get("/enderecos/cep/01001000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].cep").value("01001000"));
    }

    @Test
    void getByCepReturnsEmptyListWhenAddressDoesNotExist() throws Exception {
        when(enderecoService.findByCep("99999999")).thenReturn(List.of());

        mockMvc.perform(get("/enderecos/cep/99999999"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void getByCepReturnsBadRequestWhenCepIsMalformed() throws Exception {
        when(enderecoService.findByCep("12AB"))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "CEP inválido"));

        mockMvc.perform(get("/enderecos/cep/12AB"))
                .andExpect(status().isBadRequest());
    }

    private Endereco endereco(String cep) {
        Endereco endereco = new Endereco();
        endereco.setCep(cep);
        return endereco;
    }
}
