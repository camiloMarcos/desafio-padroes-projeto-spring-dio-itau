package one.digitalinnovation.desafio_padroes_projeto_spring.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;

import one.digitalinnovation.desafio_padroes_projeto_spring.models.Prestador;
import one.digitalinnovation.desafio_padroes_projeto_spring.services.PrestadorService;
import one.digitalinnovation.desafio_padroes_projeto_spring.dtos.PrestadorDto;
import org.springframework.http.ResponseEntity;
import java.util.ArrayList;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;

import jakarta.validation.Valid;




@RestController
@RequestMapping("/prestadores")
public class PrestadorController{
    
    @Autowired
    private PrestadorService prestadorService;
    @Autowired
    private ModelMapper modelMapper;



    @GetMapping
    public ResponseEntity<List<PrestadorDto>> findAll() {
        List<Prestador> list = prestadorService.findAll();
        List<PrestadorDto> listDto = new ArrayList<>();


        for (Prestador obj: list){
            listDto.add(modelMapper.map(obj, PrestadorDto.class));
        }
        return ResponseEntity.ok().body(listDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PrestadorDto> findById(@PathVariable Long id) {
        Prestador prestador = prestadorService.findById(id);
        return ResponseEntity.ok().body(modelMapper.map(prestador, PrestadorDto.class));
    }

    @PostMapping
    public ResponseEntity<PrestadorDto> save(@Valid @RequestBody PrestadorDto prestadorDto) {
        Prestador prestador = modelMapper.map(prestadorDto, Prestador.class);
        Prestador prestadorSalvo = prestadorService.save(prestador);
        return ResponseEntity.ok().body(modelMapper.map(prestadorSalvo, PrestadorDto.class));
    }
 
    @PutMapping("/{id}")
    public ResponseEntity<PrestadorDto> update(@PathVariable Long id, @Valid @RequestBody PrestadorDto prestadorDto) {
        Prestador prestador = modelMapper.map(prestadorDto, Prestador.class);
        Prestador prestadorUp = prestadorService.update(id, prestador);
        return ResponseEntity.ok().body(modelMapper.map(prestadorUp, PrestadorDto.class));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        prestadorService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/cpf/{cpf}")
    public ResponseEntity<PrestadorDto> findByCpf(@PathVariable String cpf) {
        Prestador prestador = prestadorService.findByCpf(cpf);
        return ResponseEntity.ok().body(modelMapper.map(prestador, PrestadorDto.class));
    }

    @GetMapping("/nome/{nome}")
    public ResponseEntity<List<PrestadorDto>> findByNomeIgnoreCaseContaining(@PathVariable String nome) {
        List<Prestador> prestadores = prestadorService.findByNomeIgnoreCaseContaining(nome);
        List<PrestadorDto> prestadoresDto = new ArrayList<>();

        for (Prestador prestador : prestadores) {
            prestadoresDto.add(modelMapper.map(prestador, PrestadorDto.class));
        }

        return ResponseEntity.ok().body(prestadoresDto);
    }

}

