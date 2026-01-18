package canteen.user;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import canteen.user.admin.RegistrationLetter.LetterForm;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;


import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * AT0019 ADMIN CREATES REGISTRATION LETTER
 */
public class LetterFormTest {
	private static ValidatorFactory factory;
	private static Validator validator;

	@BeforeAll
	static void beforeAll() {
		factory = Validation.buildDefaultValidatorFactory();
		validator = factory.getValidator();
	}

	/**
	 * AT0019 ADMIN CREATES REGISTRATION LETTER
	 */
	@Test
	void testLetterForm() {

		LetterForm form = new LetterForm("123", "pass123");
		assertEquals("123", form.getCardID());
		assertEquals("pass123", form.getPassword());

		LetterForm formNew = new LetterForm();
		formNew.setCardID("567");
		formNew.setPassword("567pass");

		assertEquals("567", formNew.getCardID());
		assertEquals("567pass", formNew.getPassword());

	}

	/**
	 * AT0019 ADMIN CREATES REGISTRATION LETTER
	 */
	@Test
	void validFormHasNoViolations() {
		LetterForm form = new LetterForm("123", "pass123");
		Set<ConstraintViolation<LetterForm>> violations = validator.validate(form);
		assertThat(violations).isEmpty();
	}


	/**
	 * AT0019 ADMIN CREATES REGISTRATION LETTER
	 */
	@Test
	void emptyFieldsCauseViolations() {
		LetterForm invalidForm = new LetterForm("", "");
		Set<ConstraintViolation<LetterForm>> violations = validator.validate(invalidForm);
		assertThat(violations).hasSize(2);
		assertThat(violations)
			.extracting(violation -> violation.getPropertyPath().toString())
			.containsExactlyInAnyOrder("cardID", "password");
	}

	/**
	 * AT0019 ADMIN CREATES REGISTRATION LETTER
	 */
	@Test
	void nullFieldsCauseViolations() {
		LetterForm invalidForm = new LetterForm(null, null);
		Set<ConstraintViolation<LetterForm>> violations = validator.validate(invalidForm);
		assertThat(violations).hasSize(2);
		assertThat(violations)
			.extracting(violation -> violation.getPropertyPath().toString())
			.containsExactlyInAnyOrder("cardID", "password");
	}
}
