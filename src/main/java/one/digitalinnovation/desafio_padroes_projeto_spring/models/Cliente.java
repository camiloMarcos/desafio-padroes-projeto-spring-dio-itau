package one.digitalinnovation.desafio_padroes_projeto_spring.models;

import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;


@Entity
public class Cliente {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    
    @Column(unique = true)
    private String cpf;
    private String email;
    private String telefone;
    private String numero;
    
    // Relacionamento N-1
    @ManyToOne
    //@JoinColumn(name = "endereco_id")
    private Endereco endereco;
    
    //relacionamento N-N 
    @ManyToMany
    @JoinTable(
        name = "cliente_prestador",
        joinColumns = @JoinColumn(name = "cliente_id"),
        inverseJoinColumns = @JoinColumn(name = "prestador_id")
    )
    private List<Prestador> prestadores;

    // CONSTRUTORES
    public Cliente() {
    }

    public Cliente(String nome, String cpf, String email, String telefone, Endereco endereco,
            List<Prestador> prestadores) {
        this.nome = nome;
        this.cpf = cpf;
        this.email = email;
        this.telefone = telefone;
        this.endereco = endereco;
        this.prestadores = prestadores;
    } 

    // GETTERS E SETTERS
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

    public Endereco getEndereco() {
        return endereco;
    }
    public void setEndereco(Endereco endereco) {
        this.endereco = endereco;
    }

    public List<Prestador> getPrestadores() {
        return prestadores;
    }
    public void setPrestadores(List<Prestador> prestadores) {
        this.prestadores = prestadores;
    }





}
