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

class PrestadorDtoValidationTest {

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
    void acceptsValidCpfWithOrWithoutPunctuation() {
        PrestadorDto prestadorFormatado = prestador("529.982.247-25");
        PrestadorDto prestadorSemPontuacao = prestador("52998224725");

        assertTrue(validator.validate(prestadorFormatado).isEmpty());
        assertTrue(validator.validate(prestadorSemPontuacao).isEmpty());
    }

    @Test
    void rejectsMissingName() {
        PrestadorDto prestador = prestador("529.982.247-25");
        prestador.setNome(" ");

        Set<ConstraintViolation<PrestadorDto>> violations = validator.validate(prestador);

        assertTrue(violations.stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("nome")));
    }

    @Test
    void rejectsMissingCpf() {
        PrestadorDto prestador = prestador("529.982.247-25");
        prestador.setCpf(" ");

        Set<ConstraintViolation<PrestadorDto>> violations = validator.validate(prestador);

        assertTrue(violations.stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("cpf")));
    }

    @Test
    void rejectsInvalidCpf() {
        PrestadorDto prestador = prestador("123");

        Set<ConstraintViolation<PrestadorDto>> violations = validator.validate(prestador);

        assertTrue(violations.stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("cpf")));
    }

    @Test
    void rejectsClientSuppliedId() {
        PrestadorDto prestador = prestador("529.982.247-25");
        prestador.setId(1L);

        Set<ConstraintViolation<PrestadorDto>> violations = validator.validate(prestador);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .anyMatch(violation -> violation.getPropertyPath().toString().equals("id")));
    }

    private PrestadorDto prestador(String cpf) {
        PrestadorDto prestador = new PrestadorDto();
        prestador.setNome("Carlos Souza");
        prestador.setCpf(cpf);
        return prestador;
    }
}
