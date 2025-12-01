package kickstart.user;

import jakarta.validation.constraints.NotEmpty;

/**
 * Stores the new password that is inputted when a {@link User} changes their password.
 */
public class ChangePasswordForm {

	@NotEmpty
	private String newPassword;

	@NotEmpty
	private String newPasswordCheck;

	public ChangePasswordForm() {}

	public ChangePasswordForm(String newPassword, String newPasswordCheck) {
		this.newPassword = newPassword;
		this.newPasswordCheck = newPasswordCheck;
	}

	public boolean isNewPasswordMatching() {
		if (newPassword == null || newPasswordCheck == null) {
			return false;
		}

		return newPassword.equals(newPasswordCheck);
	}

	public boolean isNewPasswordMatchingWith(String password) {
		return newPassword.equals(password);
	}

	public String getNewPassword() {
		return newPassword;
	}

	public void setNewPassword(String newPassword) {
		this.newPassword = newPassword;
	}

	public String getNewPasswordCheck() {
		return newPasswordCheck;
	}

	public void setNewPasswordCheck(String newPasswordCheck) {
		this.newPasswordCheck = newPasswordCheck;
	}
}
