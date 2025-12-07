package kickstart.user;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import kickstart.user.admin.RegistrationLetter.LetterForm;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;


import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

public class LetterFormTest {
	private static ValidatorFactory factory;
	private static Validator validator;

	@BeforeAll
	static void beforeAll() {
		factory = Validation.buildDefaultValidatorFactory();
		validator = factory.getValidator();
	}

	@Test
	void testLetterForm() {

		LetterForm form = new LetterForm("123", "Carl", "Mühler", "pass123");
		assertEquals("123", form.getCardID());
		assertEquals("Carl", form.getFirstName());
		assertEquals("Mühler", form.getName());
		assertEquals("pass123", form.getPassword());

		LetterForm formNew = new LetterForm();
		formNew.setCardID("567");
		formNew.setFirstName("firstName");
		formNew.setName("Name");
		formNew.setPassword("567pass");

		assertEquals("567", formNew.getCardID());
		assertEquals("firstName", formNew.getFirstName());
		assertEquals("Name", formNew.getName());
		assertEquals("567pass", formNew.getPassword());

	}

	@Test
	void validFormHasNoViolations() {
		LetterForm form = new LetterForm("123", "Carl", "Mühler", "pass123");
		Set<ConstraintViolation<LetterForm>> violations = validator.validate(form);
		assertThat(violations).isEmpty();
	}


	@Test
	void emptyFieldsCauseViolations() {
		LetterForm invalidForm = new LetterForm("", "", "", "");
		Set<ConstraintViolation<LetterForm>> violations = validator.validate(invalidForm);
		assertThat(violations).hasSize(4);
		assertThat(violations)
			.extracting(violation -> violation.getPropertyPath().toString())
			.containsExactlyInAnyOrder("cardID", "firstName", "name", "password");
	}

	@Test
	void nullFieldsCauseViolations() {
		LetterForm invalidForm = new LetterForm(null, null, null, null);
		Set<ConstraintViolation<LetterForm>> violations = validator.validate(invalidForm);
		assertThat(violations).hasSize(4);
		assertThat(violations)
			.extracting(violation -> violation.getPropertyPath().toString())
			.containsExactlyInAnyOrder("cardID", "firstName", "name", "password");
	}
}
