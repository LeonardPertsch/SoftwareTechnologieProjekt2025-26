package kickstart.customer;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class RegistrationFormTest {

	private Validator validator;

	@BeforeEach
	void setup() {
		ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
		validator = factory.getValidator();
	}

	@Test
	void validFormHasNoViolations() {
		// --- GIVEN ---
		RegistrationForm form = new RegistrationForm("1234567890","Bob", "bob@example.com", "pw123", "pw123");

		// --- WHEN ---
		Set<ConstraintViolation<RegistrationForm>> violations = validator.validate(form);

		// --- THEN ---
		assertThat(violations).isEmpty();
	}

	@Test
	void emptyFieldsCauseViolations() {
		// --- GIVEN ---
		RegistrationForm form = new RegistrationForm("","", "", "", "");

		// --- WHEN ---
		Set<ConstraintViolation<RegistrationForm>> violations = validator.validate(form);

		// --- THEN ---
		assertThat(violations).isNotEmpty(); // CardID ,name, email, password, passwordCheck all @NotEmpty
	}
}
