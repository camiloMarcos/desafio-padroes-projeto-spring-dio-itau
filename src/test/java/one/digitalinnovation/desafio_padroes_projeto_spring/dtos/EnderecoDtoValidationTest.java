package one.digitalinnovation.desafio_padroes_projeto_spring.dtos;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class EnderecoDtoValidationTest {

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

    @ParameterizedTest
    @MethodSource("validCeps")
    void acceptsEightDigitCepWithOrWithoutHyphen(String cep) {
        EnderecoDto endereco = new EnderecoDto();
        endereco.setCep(cep);

        assertTrue(validator.validate(endereco).isEmpty());
    }

    @ParameterizedTest
    @MethodSource("invalidCeps")
    void rejectsMissingOrMalformedCep(String cep) {
        EnderecoDto endereco = new EnderecoDto();
        endereco.setCep(cep);

        Set<ConstraintViolation<EnderecoDto>> violations = validator.validate(endereco);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
                .allMatch(violation -> violation.getPropertyPath().toString().equals("cep")));
    }

    private static Stream<String> validCeps() {
        return Stream.of("01001000", "01001-000");
    }

    private static Stream<String> invalidCeps() {
        return Stream.of(null, "", " ", "12AB", "1234567", "123456789", "12 345678", "01001--000");
    }
}
