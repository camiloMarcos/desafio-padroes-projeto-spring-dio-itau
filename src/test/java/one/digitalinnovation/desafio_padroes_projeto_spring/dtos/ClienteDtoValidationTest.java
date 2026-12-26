package one.digitalinnovation.desafio_padroes_projeto_spring.dtos;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class ClienteDtoValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void createValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    @Test
    void rejectsMissingAddress() {
        ClienteDto cliente = clienteComCep("01001000");
        cliente.setEndereco(null);

        Set<ConstraintViolation<ClienteDto>> violations = validator.validate(cliente);

        assertTrue(violations.stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("endereco")));
    }

    @Test
    void rejectsCepWithInvalidFormat() {
        ClienteDto cliente = clienteComCep("12AB");
        EnderecoDto endereco = new EnderecoDto();
        endereco.setCep("12AB");
        cliente.setEndereco(endereco);

        Set<ConstraintViolation<ClienteDto>> violations = validator.validate(cliente);

        assertTrue(violations.stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("endereco.cep")));
    }

    @Test
    void acceptsCepWithOrWithoutHyphen() {
        ClienteDto clienteComHifen = clienteComCep("01001-000");
        ClienteDto clienteSemHifen = clienteComCep("01001000");

        assertTrue(validator.validate(clienteComHifen).isEmpty());
        assertTrue(validator.validate(clienteSemHifen).isEmpty());
    }

    @Test
    void rejectsMissingNameAndAcceptsNonblankCpfWithoutFormatValidation() {
        ClienteDto cliente = clienteComCep("01001000");
        cliente.setNome(" ");
        cliente.setCpf("123");

        Set<ConstraintViolation<ClienteDto>> violations = validator.validate(cliente);

        assertTrue(violations.stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("nome")));
        assertFalse(violations.stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("cpf")));
    }

    @Test
    void allowsEmailAndPhoneToBeOmitted() {
        ClienteDto cliente = clienteComCep("01001000");

        assertTrue(validator.validate(cliente).isEmpty());
    }

    @Test
    void rejectsInvalidEmailAndPhoneWhenProvided() {
        ClienteDto cliente = clienteComCep("01001000");
        cliente.setEmail("not-an-email");
        cliente.setTelefone("phone");

        Set<ConstraintViolation<ClienteDto>> violations = validator.validate(cliente);

        assertTrue(violations.stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("email")));
        assertTrue(violations.stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("telefone")));
    }

    @Test
    void rejectsClientSuppliedId() {
        ClienteDto cliente = clienteComCep("01001000");
        cliente.setId(1L);

        Set<ConstraintViolation<ClienteDto>> violations = validator.validate(cliente);

        assertTrue(violations.stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("id")));
    }

    private ClienteDto clienteComCep(String cep) {
        ClienteDto cliente = new ClienteDto();
        cliente.setNome("Cliente Teste");
        cliente.setCpf("529.982.247-25");
        EnderecoDto endereco = new EnderecoDto();
        endereco.setCep(cep);
        cliente.setEndereco(endereco);
        return cliente;
    }
}
