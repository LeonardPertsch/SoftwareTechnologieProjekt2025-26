package kickstart.customer;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class RegistrationFormValidationTest {

	private static ValidatorFactory factory;
	private static Validator validator;

	@BeforeAll
	static void setupAll() {
		factory = Validation.buildDefaultValidatorFactory();
		validator = factory.getValidator();
	}

	@AfterAll
	static void closeAll() {
		factory.close();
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
		assertThat(violations).hasSize(5); // name, email, password, passwordCheck all @NotEmpty
	}

	@Test
	void mismatchedPasswordsCauseViolation() {
		// --- GIVEN ---
		RegistrationForm form = new RegistrationForm("1234567890","Bob", "bob@example.com", "pw123", "pw12");

		// --- WHEN ---
		Set<ConstraintViolation<RegistrationForm>> violations = validator.validate(form);

		// --- THEN ---
		assertThat(violations).hasSize(1);
		ConstraintViolation<RegistrationForm> violation = violations.iterator().next();

		assertThat(violation.getPropertyPath().toString()).isEqualTo("passwordMatching");
		assertThat(violation.getMessage()).isEqualTo("Die Passwörter stimmen nicht überein.");

	}
}
