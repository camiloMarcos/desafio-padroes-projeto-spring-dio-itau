package one.digitalinnovation.desafio_padroes_projeto_spring.services.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import one.digitalinnovation.desafio_padroes_projeto_spring.models.Cliente;
import one.digitalinnovation.desafio_padroes_projeto_spring.models.Endereco;
import one.digitalinnovation.desafio_padroes_projeto_spring.models.Prestador;
import one.digitalinnovation.desafio_padroes_projeto_spring.services.PrestadorService;
import one.digitalinnovation.desafio_padroes_projeto_spring.repositories.PrestadorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import one.digitalinnovation.desafio_padroes_projeto_spring.repositories.EnderecoRepository;
import one.digitalinnovation.desafio_padroes_projeto_spring.services.ViaCepService;
import one.digitalinnovation.desafio_padroes_projeto_spring.services.impl.ClienteServiceImpl;
import java.util.Optional;


@Service
public class PrestadorServiceImpl  implements PrestadorService {



    @Autowired
    private PrestadorRepository prestadorRepository;
    @Autowired
    private EnderecoRepository enderecoRepository;
    @Autowired
    private ViaCepService viaCepService;




    @Override
    public List<Prestador> findAll() {
        return prestadorRepository.findAll();
    }



    @Override
    public Prestador findById(Long id) {
      return prestadorRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prestador não encontrado com id " + id));
    }
    



    //Vai verificar se o endereço do prestador já existe pelo CEP, CASO NÃO EXISTA, integrar com a API do viaCep para persistir o retorno.
    @Override
    public Prestador save(Prestador prestador) {
        validarPrestadorECPF(prestador);
        String cpf = normalizarCpf(prestador.getCpf());
        prestador.setCpf(cpf);
        // Verifica se o CPF já existe
        if (prestadorRepository.existsByCpf(cpf)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "CPF já existe");
        }
        prestador.setEndereco(resolverEndereco(prestador.getEndereco()));
        return prestadorRepository.save(prestador);
        
    }



    @Override
    public Prestador update(Long id, Prestador prestador) {
        validarPrestadorECPF(prestador);
        // Implementação do método update
        Prestador prestadorExistente = findById(id);

        String cpf = normalizarCpf(prestador.getCpf());
        if (prestadorRepository.existsByCpfAndIdNot(cpf, id)) { throw new ResponseStatusException(HttpStatus.CONFLICT, "CPF já cadastrado");}

        Endereco endereco = resolverEndereco(prestador.getEndereco());
        prestadorExistente.setNome(prestador.getNome());
        prestadorExistente.setCpf(cpf);
        prestadorExistente.setProfissao(prestador.getProfissao());
        prestadorExistente.setEndereco(endereco);
        return prestadorRepository.save(prestadorExistente);
    }



    @Override
    public void delete(Long id) {
        findById(id);
        prestadorRepository.deleteById(id);
    }



    @Override
    public List<Prestador> findByNomeIgnoreCaseContaining(String nome) {
        return prestadorRepository.findByNomeIgnoreCaseContaining(nome);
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



    private void validarPrestadorECPF(Prestador prestador) {
        if (prestador == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Dados do prestador são obrigatórios");
        }
        if (prestador.getCpf() == null || prestador.getCpf().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "CPF é obrigatório");
        }
    }

    private String normalizarCpf(String cpf) {
        return cpf.replaceAll("\\D", "");
    }


    @Override
    public Prestador findByCpf(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "CPF é obrigatório");
        }

        String cpfNormalizado = normalizarCpf(cpf);
        Prestador prestador = prestadorRepository.findByCpf(cpfNormalizado);

        if (prestador == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Prestador não encontrado com CPF " + cpf);
        }
        return prestador;
    }


}