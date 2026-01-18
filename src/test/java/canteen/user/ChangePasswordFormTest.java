package canteen.user;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;

/**
 * AT0032 CHANGE PASSWORD
 */
class ChangePasswordFormTest {

	private static final String VALID_PASSWORD = "secure_password_123";
	private static final String DIFFERENT_PASSWORD = "different_password_456";

	/**
	 * AT0032 CHANGE PASSWORD
	 */
	@Test
	void defaultConstructorInitializesFieldsToNull() {
		ChangePasswordForm form = new ChangePasswordForm();
		assertThat(form.getNewPassword()).isNull();
		assertThat(form.getNewPasswordCheck()).isNull();
	}
	/**
	 * AT0032 CHANGE PASSWORD
	 */
	@Test
	void parameterizedConstructorSetsFieldsCorrectly() {
		ChangePasswordForm form = new ChangePasswordForm(VALID_PASSWORD, VALID_PASSWORD);
		assertThat(form.getNewPassword()).isEqualTo(VALID_PASSWORD);
		assertThat(form.getNewPasswordCheck()).isEqualTo(VALID_PASSWORD);
	}

	/**
	 * AT0032 CHANGE PASSWORD
	 */
	@Test
	void gettersAndSettersWorkCorrectly() {
		ChangePasswordForm form = new ChangePasswordForm();

		form.setNewPassword(VALID_PASSWORD);
		form.setNewPasswordCheck(DIFFERENT_PASSWORD);

		assertThat(form.getNewPassword()).isEqualTo(VALID_PASSWORD);
		assertThat(form.getNewPasswordCheck()).isEqualTo(DIFFERENT_PASSWORD);
	}

	/**
	 * AT0032 CHANGE PASSWORD
	 */
	@Test
	void isNewPasswordMatchingReturnsTrueWhenPasswordsMatch() {
		ChangePasswordForm form = new ChangePasswordForm(VALID_PASSWORD, VALID_PASSWORD);
		assertThat(form.isNewPasswordMatching()).isTrue();
	}

	/**
	 * AT0032 CHANGE PASSWORD
	 */
	@Test
	void isNewPasswordMatchingReturnsFalseWhenPasswordsDiffer() {
		ChangePasswordForm form = new ChangePasswordForm(VALID_PASSWORD, DIFFERENT_PASSWORD);
		assertThat(form.isNewPasswordMatching()).isFalse();
	}


	/**
	 * AT0032 CHANGE PASSWORD
	 */
	@Test
	void isNewPasswordMatchingReturnsFalseWhenNewPasswordIsNull() {
		ChangePasswordForm form = new ChangePasswordForm(null, VALID_PASSWORD);
		assertThat(form.isNewPasswordMatching()).isFalse();
	}
	/**
	 * AT0032 CHANGE PASSWORD
	 */
	@Test
	void isNewPasswordMatchingReturnsFalseWhenNewPasswordCheckIsNull() {
		ChangePasswordForm form = new ChangePasswordForm(VALID_PASSWORD, null);
		assertThat(form.isNewPasswordMatching()).isFalse();
	}
	/**
	 * AT0032 CHANGE PASSWORD
	 */
	@Test
	void isNewPasswordMatchingWithReturnsTrueWhenItMatchesExistingPassword() {
		ChangePasswordForm form = new ChangePasswordForm(VALID_PASSWORD, DIFFERENT_PASSWORD);
		assertThat(form.isNewPasswordMatchingWith(VALID_PASSWORD)).isTrue();
	}
	/**
	 * AT0032 CHANGE PASSWORD
	 */
	@Test
	void isNewPasswordMatchingWithReturnsFalseWhenItDoesNotMatchExistingPassword() {
		ChangePasswordForm form = new ChangePasswordForm(VALID_PASSWORD, DIFFERENT_PASSWORD);
		assertThat(form.isNewPasswordMatchingWith(DIFFERENT_PASSWORD)).isFalse();
	}
}