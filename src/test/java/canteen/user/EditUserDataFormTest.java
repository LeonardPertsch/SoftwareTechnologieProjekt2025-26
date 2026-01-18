package canteen.user;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

/**
 * AT0033 CHANGE EMAIL WITH AUTO LOGOUT
 */
class EditUserDataFormTest {

	private static final String USERNAME = "testUser";
	private static final String EMAIL = "user@example.com";
	private static final String ROLE = "CUSTOMER";

	private static final String NEW_USERNAME = "newUser";
	private static final String NEW_EMAIL = "new@example.com";
	private static final String NEW_ROLE = "STAFF";

	/**
	 * AT0033 CHANGE EMAIL WITH AUTO LOGOUT
	 */
	@Test
	void parameterizedConstructorAndGettersWork() {
		EditUserDataForm form = new EditUserDataForm(USERNAME, EMAIL, ROLE);

		assertThat(form.getUsername()).isEqualTo(USERNAME);
		assertThat(form.getEmail()).isEqualTo(EMAIL);
		assertThat(form.getRole()).isEqualTo(ROLE);
	}

	/**
	 * AT0033 CHANGE EMAIL WITH AUTO LOGOUT
	 */
	@Test
	void settersWorkCorrectly() {
		EditUserDataForm form = new EditUserDataForm(USERNAME, EMAIL, ROLE);

		form.setUsername(NEW_USERNAME);
		form.setEmail(NEW_EMAIL);
		form.setRole(NEW_ROLE);

		assertThat(form.getUsername()).isEqualTo(NEW_USERNAME);
		assertThat(form.getEmail()).isEqualTo(NEW_EMAIL);
		assertThat(form.getRole()).isEqualTo(NEW_ROLE);
	}

	/**
	 * AT0033 CHANGE EMAIL WITH AUTO LOGOUT
	 */
	@Test
	void canHandleNullRole() {
		EditUserDataForm form = new EditUserDataForm(USERNAME, EMAIL, null);

		assertThat(form.getRole()).isNull();
	}
}