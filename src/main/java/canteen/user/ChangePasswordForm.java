package canteen.user;

import jakarta.validation.constraints.NotEmpty;

/**
 * Stores the new password that is inputted when a {@link User} changes their password.
 */
public class ChangePasswordForm {

	@NotEmpty
	private String newPassword;

	@NotEmpty
	private String newPasswordCheck;

	/**
	 * Default constructor creating an empty ChangePasswordForm.
	 */
	public ChangePasswordForm() {}


	/**
	 * Creates a ChangePasswordForm with the specified passwords.
	 *
	 * @param newPassword The new password
	 * @param newPasswordCheck The new password entered again for verification
	 */
	public ChangePasswordForm(String newPassword, String newPasswordCheck) {
		this.newPassword = newPassword;
		this.newPasswordCheck = newPasswordCheck;
	}

	/**
	 * Checks if the new password and its confirmation match.
	 *
	 * @return true if both passwords match, false otherwise
	 */
	public boolean isNewPasswordMatching() {
		if (newPassword == null || newPasswordCheck == null) {
			return false;
		}

		return newPassword.equals(newPasswordCheck);
	}

	/**
	 * Checks if the new password matches a given password.
	 *
	 * @param password The password to compare with
	 * @return true if the new password matches the given password, false otherwise
	 */
	public boolean isNewPasswordMatchingWith(String password) {
		return newPassword.equals(password);
	}

	/**
	 * Returns the new password.
	 *
	 * @return The new password string
	 */
	public String getNewPassword() {
		return newPassword;
	}

	/**
	 * Sets the new password.
	 *
	 * @param newPassword The new password to set
	 */
	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}


	/**
	 * Returns the password confirmation.
	 *
	 * @return The password confirmation string
	 */
	public String getNewPasswordCheck() {
		return newPasswordCheck;
	}


	/**
	 * Sets the password confirmation.
	 *
	 * @param newPasswordCheck The password confirmation to set
	 */
	public void setNewPasswordCheck(String newPasswordCheck) {
		this.newPasswordCheck = newPasswordCheck;
	}
}
