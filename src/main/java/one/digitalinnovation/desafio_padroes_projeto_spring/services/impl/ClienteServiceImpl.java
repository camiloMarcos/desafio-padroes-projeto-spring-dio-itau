package one.digitalinnovation.desafio_padroes_projeto_spring.services.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import one.digitalinnovation.desafio_padroes_projeto_spring.models.Endereco;


import one.digitalinnovation.desafio_padroes_projeto_spring.models.Cliente;
import one.digitalinnovation.desafio_padroes_projeto_spring.repositories.ClienteRepository;
import one.digitalinnovation.desafio_padroes_projeto_spring.repositories.EnderecoRepository;
import one.digitalinnovation.desafio_padroes_projeto_spring.services.ClienteService;
import one.digitalinnovation.desafio_padroes_projeto_spring.services.ViaCepService;
/*primeiro o básico, depois vamos faazer a regra de négocio, tratamento de exceções e pequenas validações*? */

@Service
public class ClienteServiceImpl implements ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;
    @Autowired
    private EnderecoRepository enderecoRepository;
    @Autowired
    private ViaCepService viaCepService;


    // 1. BUSCAR TODOS OS CLIENTES
    public List<Cliente> findAll() {
        return clienteRepository.findAll();
    }

    // 2. BUSCAR CLIENTE POR ID, trata a exceção caso o id não exista.
    public Cliente findById(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado com id " + id));
    }

    // 3. SALVAR UM NOVO CLIENTE.
    // 3.1 Verifica se o CPF já existe antes de salvar.
    // 3.2 Verificar se o endereço do cliente já existe pelo CEP, CASO NÃO EXISTA, integrar com a API do viaCep para persistir o retorno.
    // insrir cliente , vinculadndo o endereço (novo ou existente).
     public Cliente save(Cliente cliente) {
       String cpf = normalizarCpf(cliente.getCpf());
       cliente.setCpf(cpf);
       if (clienteRepository.existsByCpf(cpf)) {
           throw new ResponseStatusException(HttpStatus.CONFLICT, "CPF já existe");
       }

        cliente.setEndereco(resolverEndereco(cliente.getEndereco()));
       return clienteRepository.save(cliente);
    } 

    
    // 4. ATUALIZAR um cliente. validando o ID, CPF duplicado E endereço.
    public Cliente update(Long id, Cliente cliente) {
        Cliente clienteExiste = findById(id);

        String cpf = normalizarCpf(cliente.getCpf());
        if (clienteRepository.existsByCpfAndIdNot(cpf, id)) { throw new ResponseStatusException(HttpStatus.CONFLICT, "CPF já cadastrado"
    );
}
        Endereco endereco = resolverEndereco(cliente.getEndereco());
        clienteExiste.setNome(cliente.getNome()); 
        clienteExiste.setCpf(cpf);
        clienteExiste.setEmail(cliente.getEmail());
        clienteExiste.setTelefone(cliente.getTelefone());
        clienteExiste.setNumero(cliente.getNumero());
        clienteExiste.setEndereco(endereco);
        clienteExiste.setPrestadores(cliente.getPrestadores());
        return clienteRepository.save(clienteExiste);
    }


    // 5. Método para DELETAR um cliente pelo ID
    public void deleteById(Long id) {
        findById(id); // Verifica se o cliente existe antes de deletar
        clienteRepository.deleteById(id);
    }


    // 6. Método para BUSCAR um cliente pelo NOME
    public List<Cliente> findByNome(String nome) {
        return clienteRepository.findByNomeIgnoreCaseContaining(nome);
    }


    // 7. Método para BUSCAR um cliente pelo CPF
    public Cliente findByCpf(String cpf) {
        String cpfNormalizado = normalizarCpf(cpf);
        return clienteRepository.findByCpf(cpfNormalizado)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado com CPF " + cpf));
    }

    private String normalizarCpf(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CPF é obrigatório");
        }
        return cpf.replaceAll("\\D", "");
    }


    // 8. RESOLVE O ENDEREÇO DO CLIENTE, verificando se já existe pelo CEP ou consultando a API do ViaCep.
    private Endereco resolverEndereco(Endereco enderecoInformado) {
         if (enderecoInformado == null || enderecoInformado.getCep() == null || enderecoInformado.getCep().isBlank()) {
             throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CEP é obrigatório");
         }

         String cep = normalizarCep(enderecoInformado.getCep());
         Optional<Endereco> enderecoExistente = enderecoRepository.findByCep(cep);
         if (enderecoExistente.isEmpty()) {
             enderecoExistente = enderecoRepository.findByCep(formatarCep(cep));
         }

         return enderecoExistente.orElseGet(() -> {
             Endereco enderecoViaCep = viaCepService.consultarCep(cep);
             if (enderecoViaCep == null || enderecoViaCep.getCep() == null || enderecoViaCep.getCep().isBlank()) {
                 throw new ResponseStatusException(HttpStatus.NOT_FOUND, "CEP não encontrado");
             }
             enderecoViaCep.setCep(normalizarCep(enderecoViaCep.getCep()));
             return enderecoRepository.save(enderecoViaCep);
         });
     }

    private String normalizarCep(String cep) {
        String cepNormalizado = cep.trim();
        if (!cepNormalizado.matches("[0-9]{5}-?[0-9]{3}")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "CEP deve conter 8 dígitos, com ou sem hífen");
        }
        return cepNormalizado.replace("-", "");
    }

    private String formatarCep(String cep) {
        return cep.substring(0, 5) + "-" + cep.substring(5);
    }
}