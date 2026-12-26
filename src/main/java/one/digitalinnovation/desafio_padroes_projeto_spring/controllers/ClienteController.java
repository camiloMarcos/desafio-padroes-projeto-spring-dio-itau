package one.digitalinnovation.desafio_padroes_projeto_spring.controllers;

import java.util.ArrayList;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import one.digitalinnovation.desafio_padroes_projeto_spring.dtos.ClienteDto;
import one.digitalinnovation.desafio_padroes_projeto_spring.models.Cliente;
import one.digitalinnovation.desafio_padroes_projeto_spring.services.ClienteService;

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    @Autowired
    private ClienteService clienteService;
    @Autowired
    private  ModelMapper modelMapper;


    // Método para BUSCAR TODOS os clientes
    @GetMapping
    public ResponseEntity<List<ClienteDto>> findAll(){
        List<Cliente> list = clienteService.findAll();
        List<ClienteDto> listDto = new ArrayList<>();

        for (Cliente obj: list){
            listDto.add(modelMapper.map(obj, ClienteDto.class));
        }
            return ResponseEntity.ok().body(listDto);
    }
 
 
    // Método para BUSCAR um cliente pelo ID
    @GetMapping("/{id}")
    public ResponseEntity<ClienteDto> findById(@PathVariable Long id){
        Cliente cliente = clienteService.findById(id);
        return ResponseEntity.ok().body(modelMapper.map(cliente, ClienteDto.class));
    }

    // Método para CRIAR/SALVAR um cliente
    // verificar se o edereço do cliente já existe pelo cep
    @PostMapping
    public ResponseEntity <ClienteDto> save(@Valid @RequestBody ClienteDto clienteDto){
        Cliente cliente = modelMapper.map(clienteDto, Cliente.class);
        Cliente clienteSalvo = clienteService.save(cliente);
        return ResponseEntity.ok().body(modelMapper.map(clienteSalvo, ClienteDto.class));
    }


    // Método para ATUALIZAR um cliente
    @PutMapping("/{id}")
    public ResponseEntity <ClienteDto> update(@PathVariable Long id, @Valid @RequestBody ClienteDto clienteDto){
       Cliente cliente = modelMapper.map(clienteDto, Cliente.class);
       Cliente clienteUp = clienteService.update(id, cliente);
        return ResponseEntity.ok().body(modelMapper.map(clienteUp, ClienteDto.class));
        }


    // Método para DELETAR um cliente pelo ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id){
        clienteService.deleteById(id);
        return ResponseEntity.noContent().build();
    }



    // Método para BUSCAR um cliente pelo NOME *OBS. tratamento de excessão, para quando a lista voltar vazia, não foi feito, pois não tive tempo de estudar a fundo o assunto, mas é algo que pretendo estudar e implementar futuramente.
    @GetMapping("/nome/{nome}")
    public ResponseEntity<List<ClienteDto>> findByNome(@PathVariable String nome){
        List<Cliente> clientes = clienteService.findByNome(nome);
        List<ClienteDto> clientesDto = new ArrayList<>();

        for (Cliente cliente : clientes) {
            clientesDto.add(modelMapper.map(cliente, ClienteDto.class));
        }
        return ResponseEntity.ok().body(clientesDto);
    }

    // Método para BUSCAR um cliente pelo CPF
    @GetMapping("/cpf/{cpf}")
    public ResponseEntity<ClienteDto> findByCpf(@PathVariable String cpf){
        Cliente clienteCpf = clienteService.findByCpf(cpf);
        return ResponseEntity.ok().body(modelMapper.map(clienteCpf, ClienteDto.class));
    }
}


// Não priorizei os tratamentos de excerções, deixei oara fazer depois, visto que preciso entregar com brevidade 
// ESTUDAR LEITURA LINHA POR LINHA, PRINCIPALMENTE O QUE SE REFERE AOS DTOS!