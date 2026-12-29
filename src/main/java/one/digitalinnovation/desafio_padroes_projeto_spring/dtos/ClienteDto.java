package one.digitalinnovation.desafio_padroes_projeto_spring.dtos;

import java.util.List;

import org.hibernate.validator.constraints.br.CPF;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;
import jakarta.validation.constraints.Pattern;


public class ClienteDto {

    @Null(message = "O ID é gerado pelo sistema")
    private Long id;
    @NotBlank(message = "Nome é obrigatório")
    private String nome;

    @NotBlank(message = "CPF é obrigatório")
    //@CPF(message = "CPF inválido") //validação de CPF.
    private String cpf;
    @Email(message = "E-mail inválido")
    private String email;
    @Pattern(
            regexp = "^(?:\\s*|(?:\\+55\\s?)?(?:\\(?[1-9][0-9]\\)?\\s?)?[2-9][0-9]{3,4}-?[0-9]{4})$",
            message = "Telefone inválido")
    private String telefone;
    private String numero;
    @NotNull(message = "Endereço é obrigatório")
    @Valid
    private EnderecoDto endereco;
    private List<PrestadorDto> prestadores;

    public ClienteDto() {
    }

    public ClienteDto(String nome, String cpf, String email, String telefone) {
        this.nome = nome;
        this.cpf = cpf;
        this.email = email;
        this.telefone = telefone;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public EnderecoDto getEndereco() {
        return endereco;
    }

    public void setEndereco(EnderecoDto endereco) {
        this.endereco = endereco;
    }

    public List<PrestadorDto> getPrestadores() {
        return prestadores;
    }

    public void setPrestadores(List<PrestadorDto> prestadores) {
        this.prestadores = prestadores;
    }
}
