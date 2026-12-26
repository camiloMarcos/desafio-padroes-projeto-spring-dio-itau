package one.digitalinnovation.desafio_padroes_projeto_spring.services.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import one.digitalinnovation.desafio_padroes_projeto_spring.repositories.EnderecoRepository;
import one.digitalinnovation.desafio_padroes_projeto_spring.services.EnderecoService;
import one.digitalinnovation.desafio_padroes_projeto_spring.services.ViaCepService;
import one.digitalinnovation.desafio_padroes_projeto_spring.models.Endereco;



@Service
public class EnderecoServiceImpl implements EnderecoService {

    @Autowired
    private EnderecoRepository enderecoRepository;
    @Autowired
    private ViaCepService viaCepService;


    // LISTAR TODOS OS ENDEREÇOS
    @Override
    public List<Endereco> findAll() {
        return enderecoRepository.findAll();
    }


    // BUSCAR ENDEREÇO POR ID
    @Override
    public Endereco findById(Long id) {
        return enderecoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Endereço não encontrado com id " + id));
    }


    // SALVA OU REUTILIZA O ENDEREÇO-BASE DO CEP
    @Override
    public Endereco save(Endereco endereco) {
        if (endereco == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Endereço é obrigatório");
        }

        String cep = validarCep(endereco.getCep());
        List<Endereco> enderecosExistentes = buscarPorCepNormalizado(cep);
        if (!enderecosExistentes.isEmpty()) {
            return enderecosExistentes.get(0);
        }

        Endereco enderecoViaCep = viaCepService.consultarCep(cep);
        if (enderecoViaCep == null || enderecoViaCep.getCep() == null || enderecoViaCep.getCep().isBlank()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "CEP não encontrado");
        }

        enderecoViaCep.setCep(validarCep(enderecoViaCep.getCep()));
        return enderecoRepository.save(enderecoViaCep);
    }


    // ATUALIZAR ENDEREÇO-BASE
    // Atualmente, valida o endereço e o CEP, verifica se o ID existe, evita conflito quando o CEP muda e copia todos os campos
    // estudar a leitura desse método, saber quais validações existem, o que está acontecendo.
    // Vericica se o endececo é nulo antes de atualizar.
    // Verifica se o ID do endereço existe antes de atualizar.
    @Override
    public Endereco update(Long id, Endereco endereco) {
        if (endereco == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Endereço é obrigatório");
        }

        Endereco enderecoExistente = findById(id);
        String novoCep = validarCep(endereco.getCep());
        String cepAtual = normalizarCep(enderecoExistente.getCep());

        if (!novoCep.equals(cepAtual)
                && !buscarPorCepNormalizado(novoCep).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Já existe um endereço cadastrado com esse CEP");
        }

        enderecoExistente.setCep(novoCep);
        enderecoExistente.setLogradouro(endereco.getLogradouro());
        enderecoExistente.setComplemento(endereco.getComplemento());
        enderecoExistente.setUnidade(endereco.getUnidade());
        enderecoExistente.setBairro(endereco.getBairro());
        enderecoExistente.setLocalidade(endereco.getLocalidade());
        enderecoExistente.setUf(endereco.getUf());
        enderecoExistente.setEstado(endereco.getEstado());
        enderecoExistente.setRegiao(endereco.getRegiao());
        enderecoExistente.setIbge(endereco.getIbge());
        enderecoExistente.setGia(endereco.getGia());
        enderecoExistente.setDdd(endereco.getDdd());
        enderecoExistente.setSiafi(endereco.getSiafi());

        return enderecoRepository.save(enderecoExistente);
    }


    // DELETAR ENDEREÇO
    // Verifica a existência antes de excluir.
    @Override
    public void deleteById(Long id) {
        findById(id); // Verifica se o endereço existe antes de deletar
        enderecoRepository.deleteById(id);
    }


    // BUSCAR ENDEREÇO POR CEP
    // estudar a leitura desse método, saber quais validações existem, quais faltam, o que está acontecendo.
    @Override
    public List<Endereco> findByCep(String cep) {
        return buscarPorCepNormalizado(validarCep(cep));
    }

    private List<Endereco> buscarPorCepNormalizado(String cep) {
        List<Endereco> enderecos = new ArrayList<>(enderecoRepository.findAllByCep(cep));
        enderecos.addAll(enderecoRepository.findAllByCep(formatarCep(cep)));
        return enderecos;
    }

    private String validarCep(String cep) {
        if (cep == null || cep.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CEP é obrigatório");
        }

        String cepNormalizado = cep.trim();

        if (!cepNormalizado.matches("[0-9]{5}-?[0-9]{3}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "CEP deve conter 8 dígitos, com ou sem hífen");
        }

        return normalizarCep(cepNormalizado);
    }

    private String normalizarCep(String cep) {
        return cep == null ? null : cep.trim().replace("-", "");
    }

    private String formatarCep(String cep) {
        return cep.substring(0, 5) + "-" + cep.substring(5);
    }



    // BUSCAR ENDEREÇOS PELO CEP
    @Override
    public List<Endereco> findAllByCep(String cep) {
        return enderecoRepository.findAllByCep(cep);
    }
  
}