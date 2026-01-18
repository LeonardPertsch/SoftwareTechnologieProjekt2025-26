package canteen.user;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * AT0020 VALID REGISTRATION
 * AT0021 FAILED REGISTRATION
 */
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


	/**
	 * AT0020 VALID REGISTRATION
	 */
	@Test
	void validFormHasNoViolations() {
		// --- GIVEN ---
		RegistrationForm form = new RegistrationForm("1234567890","Bob", "bob@example.com", "pw123", "pw123");
		form.setCardPassword("aaaaaa");

		// --- WHEN ---
		Set<ConstraintViolation<RegistrationForm>> violations = validator.validate(form);

		// --- THEN ---
		assertThat(violations).isEmpty();
	}


	/**
	 * AT0021 FAILED REGISTRATION
	 */
	@Test
	void emptyFieldsCauseViolations() {
		// --- GIVEN ---
		RegistrationForm form = new RegistrationForm("","", "", "", "");
		form.setCardPassword(""); // Add empty card password

		// --- WHEN ---
		Set<ConstraintViolation<RegistrationForm>> violations = validator.validate(form);

		// --- THEN ---
		assertThat(violations).hasSize(6); // name, email, password, passwordCheck, cardID, cardPassword all @NotEmpty
	}

	/**
	 * AT0021 FAILED REGISTRATION
	 */
	@Test
	void mismatchedPasswordsCauseViolation() {
		// --- GIVEN ---
		RegistrationForm form = new RegistrationForm("1234567890","Bob", "bob@example.com", "pw123", "pw12");
		form.setCardPassword("aaaaaa");

		// --- WHEN ---
		Set<ConstraintViolation<RegistrationForm>> violations = validator.validate(form);

		// --- THEN ---
		assertThat(violations).hasSize(1);
		ConstraintViolation<RegistrationForm> violation = violations.iterator().next();

		assertThat(violation.getPropertyPath().toString()).isEqualTo("passwordMatching");
		assertThat(violation.getMessage()).isEqualTo("The passwords don't match.");

	}
}