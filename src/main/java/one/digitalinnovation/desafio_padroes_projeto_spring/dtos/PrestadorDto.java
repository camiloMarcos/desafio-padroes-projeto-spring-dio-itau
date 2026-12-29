package one.digitalinnovation.desafio_padroes_projeto_spring.dtos;

import jakarta.validation.constraints.NotBlank;
import

public class PrestadorDto {

    private Long id;
    private String nome;
    
    @NotBlank(message = "CPF é obrigatório")
    //@CPF(message = "CPF inválido") //validação de CPF
    private String cpf;
    private String profissao;
    private EnderecoDto endereco;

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

    public String getProfissao() {
        return profissao;
    }

    public void setProfissao(String profissao) {
        this.profissao = profissao;
    }

    public EnderecoDto getEndereco() {
        return endereco;
    }

    public void setEndereco(EnderecoDto endereco) {
        this.endereco = endereco;
    }
}
