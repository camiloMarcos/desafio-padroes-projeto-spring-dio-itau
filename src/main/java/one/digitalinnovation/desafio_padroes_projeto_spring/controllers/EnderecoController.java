package one.digitalinnovation.desafio_padroes_projeto_spring.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import one.digitalinnovation.desafio_padroes_projeto_spring.services.EnderecoService;
import org.modelmapper.ModelMapper;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;

import one.digitalinnovation.desafio_padroes_projeto_spring.dtos.EnderecoDto;
import one.digitalinnovation.desafio_padroes_projeto_spring.models.Endereco;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import jakarta.validation.Valid;





@RestController
@RequestMapping("/enderecos")
public class EnderecoController {

    @Autowired
    private EnderecoService enderecoService;
    @Autowired
    private ModelMapper modelMapper;


    //BUSAR TODOSOS ENDEREÇOS
    @GetMapping
    public ResponseEntity<List<EnderecoDto>> findAll() {
        List<Endereco> ebderecosList = enderecoService.findAll();
        List<EnderecoDto> enderecosDtoList = new ArrayList<>();
        for (Endereco obj : ebderecosList) {
            enderecosDtoList.add(modelMapper.map(obj, EnderecoDto.class));
        }

        return ResponseEntity.ok().body(enderecosDtoList);
    }


    
    // BUSCAR ENDEREÇO PELO ID
    @GetMapping("/{id}")
    public ResponseEntity<EnderecoDto> findById(@PathVariable Long id) {
        Endereco endereco = enderecoService.findById(id);
        return ResponseEntity.ok().body(modelMapper.map(endereco, EnderecoDto.class));
    }


    // SALVAR ENDEREÇO
    @PostMapping
    public ResponseEntity<EnderecoDto> save(@Valid @RequestBody EnderecoDto enderecoDto) {
        Endereco endereco = modelMapper.map(enderecoDto, Endereco.class);
        Endereco enderecoSalvo = enderecoService.save(endereco);
        return ResponseEntity.ok().body(modelMapper.map(enderecoSalvo, EnderecoDto.class));
    }
    
    

    // ATUALIZAR ENDEREÇ
    @PutMapping("/{id}")
    public ResponseEntity<EnderecoDto> update(
            @PathVariable Long id,
            @Valid @RequestBody EnderecoDto enderecoDto) {
        Endereco endereco = modelMapper.map(enderecoDto, Endereco.class);
        Endereco enderecoAtualizado = enderecoService.update(id, endereco);
        return ResponseEntity.ok().body(modelMapper.map(enderecoAtualizado, EnderecoDto.class));
    }


    // DELETAR ENDEREÇO
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        enderecoService.deleteById(id);
        return ResponseEntity.noContent().build();
    }


    // BUSCAR ENDEREÇO PELO CEP
    @GetMapping("/cep/{cep}")
    public ResponseEntity<List<EnderecoDto>> findByCep(@PathVariable String cep) {
        List<Endereco> enderecos = enderecoService.findByCep(cep);
        List<EnderecoDto> enderecosDto = enderecos.stream()
                .map(endereco -> modelMapper.map(endereco, EnderecoDto.class))
                .toList();
        return ResponseEntity.ok().body(enderecosDto);
    }

}
