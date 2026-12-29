package one.digitalinnovation.desafio_padroes_projeto_spring.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import one.digitalinnovation.desafio_padroes_projeto_spring.config.ModelMapperConfig;
import one.digitalinnovation.desafio_padroes_projeto_spring.models.Endereco;
import one.digitalinnovation.desafio_padroes_projeto_spring.models.Prestador;
import one.digitalinnovation.desafio_padroes_projeto_spring.services.PrestadorService;

@WebMvcTest(PrestadorController.class)
@Import(ModelMapperConfig.class)
class PrestadorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PrestadorService prestadorService;

    @Test
    void getAllReturnsPrestadorList() throws Exception {
        Prestador prestador = prestador("52998224725");
        prestador.setId(1L);
        when(prestadorService.findAll()).thenReturn(List.of(prestador));

        mockMvc.perform(get("/prestadores"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nome").value("Carlos Souza"))
                .andExpect(jsonPath("$[0].cpf").value("52998224725"));
    }

    @Test
    void getByIdReturnsPrestador() throws Exception {
        Prestador prestador = prestador("52998224725");
        prestador.setId(1L);
        when(prestadorService.findById(1L)).thenReturn(prestador);

        mockMvc.perform(get("/prestadores/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Carlos Souza"));
    }

    @Test
    void getByIdReturnsNotFoundWhenPrestadorDoesNotExist() throws Exception {
        when(prestadorService.findById(99L))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Prestador não encontrado"));

        mockMvc.perform(get("/prestadores/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void postCreatesPrestadorAndReturnsOk() throws Exception {
        Prestador salvo = prestador("52998224725");
        salvo.setId(1L);
        when(prestadorService.save(any(Prestador.class))).thenReturn(salvo);

        mockMvc.perform(post("/prestadores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Carlos Souza",
                                  "cpf": "529.982.247-25",
                                  "profissao": "Eletricista"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.cpf").value("52998224725"))
                .andExpect(jsonPath("$.profissao").value("Eletricista"));

        verify(prestadorService).save(any(Prestador.class));
    }

    @Test
    void postRejectsMissingNameBeforeCallingService() throws Exception {
        mockMvc.perform(post("/prestadores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"cpf":"529.982.247-25"}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(prestadorService);
    }

    @Test
    void postRejectsInvalidCpfBeforeCallingService() throws Exception {
        mockMvc.perform(post("/prestadores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Carlos Souza","cpf":"123"}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(prestadorService);
    }

    @Test
    void postRejectsClientSuppliedIdBeforeCallingService() throws Exception {
        mockMvc.perform(post("/prestadores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"id":1,"nome":"Carlos Souza","cpf":"529.982.247-25"}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(prestadorService);
    }

    @Test
    void postReturnsConflictWhenCpfAlreadyExists() throws Exception {
        when(prestadorService.save(any(Prestador.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "CPF já existe"));

        mockMvc.perform(post("/prestadores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Carlos Souza","cpf":"529.982.247-25"}
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void putUpdatesPrestadorAndReturnsOk() throws Exception {
        Prestador atualizado = prestador("52998224725");
        atualizado.setId(1L);
        atualizado.setNome("Carlos Souza Atualizado");
        when(prestadorService.update(eq(1L), any(Prestador.class))).thenReturn(atualizado);

        mockMvc.perform(put("/prestadores/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Carlos Souza Atualizado",
                                  "cpf": "529.982.247-25",
                                  "profissao": "Eletricista"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Carlos Souza Atualizado"));

        verify(prestadorService).update(eq(1L), any(Prestador.class));
    }

    @Test
    void putRejectsInvalidCpfBeforeCallingService() throws Exception {
        mockMvc.perform(put("/prestadores/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Carlos Souza","cpf":"123"}
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(prestadorService);
    }

    @Test
    void putReturnsNotFoundWhenPrestadorDoesNotExist() throws Exception {
        when(prestadorService.update(eq(99L), any(Prestador.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Prestador não encontrado"));

        mockMvc.perform(put("/prestadores/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Carlos Souza","cpf":"529.982.247-25"}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteReturnsNoContent() throws Exception {
        mockMvc.perform(delete("/prestadores/1"))
                .andExpect(status().isNoContent());

        verify(prestadorService).delete(1L);
    }

    @Test
    void deleteReturnsNotFoundWhenPrestadorDoesNotExist() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Prestador não encontrado"))
                .when(prestadorService).delete(99L);

        mockMvc.perform(delete("/prestadores/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getByCpfReturnsPrestador() throws Exception {
        Prestador prestador = prestador("52998224725");
        prestador.setId(1L);
        when(prestadorService.findByCpf("529.982.247-25")).thenReturn(prestador);

        mockMvc.perform(get("/prestadores/cpf/529.982.247-25"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.cpf").value("52998224725"));
    }

    @Test
    void getByCpfReturnsNotFoundWhenPrestadorDoesNotExist() throws Exception {
        when(prestadorService.findByCpf("52998224725"))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Prestador não encontrado"));

        mockMvc.perform(get("/prestadores/cpf/52998224725"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getByNameReturnsMatchingPrestadores() throws Exception {
        Prestador prestador = prestador("52998224725");
        prestador.setId(1L);
        when(prestadorService.findByNomeIgnoreCaseContaining("Carlos")).thenReturn(List.of(prestador));

        mockMvc.perform(get("/prestadores/nome/Carlos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nome").value("Carlos Souza"));
    }

    @Test
    void getByNameReturnsEmptyListWhenThereAreNoMatches() throws Exception {
        when(prestadorService.findByNomeIgnoreCaseContaining("Inexistente")).thenReturn(List.of());

        mockMvc.perform(get("/prestadores/nome/Inexistente"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    private Prestador prestador(String cpf) {
        Prestador prestador = new Prestador();
        prestador.setNome("Carlos Souza");
        prestador.setCpf(cpf);
        prestador.setProfissao("Eletricista");
        Endereco endereco = new Endereco();
        endereco.setCep("01001000");
        prestador.setEndereco(endereco);
        return prestador;
    }
}
