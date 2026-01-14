package canteen.user;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;

/**
 * Stores the data that is inputted in the registration form by the user and is used to create a new {@link User}.
 */
public class RegistrationForm {
	@NotEmpty
	private String cardID, name;
	@NotEmpty
	@Email
	private String email;
	@NotEmpty
	private String password, passwordCheck;

	@NotEmpty
	private String cardPassword;

	@NotEmpty
	private String role = "USER"; // Standardwert: USER


	/**
	 * Default constructor creating an empty RegistrationForm.
	 */
	public RegistrationForm() {

	}

	/**
	 * Creates a registration form from the given parameters. The parameters can be null.
	 *
	 * @param cardID 10-digit code that must correspond to an  existing
	 * {@link canteen.user.admin.RegistrationLetter.RegistrationCode}.
	 * @param name name for the new {@link User}.
	 * @param email email for the new {@link User}.
	 * @param password password for the new {@link User}.
	 */
	public RegistrationForm(String cardID, String name, String email, String password) {
		this.name = name;
		this.email = email;
		this.password = password;
		this.cardID = cardID;
		this.role = "USER";
	}

	/**
	 * Creates a registration form from the given parameters. The parameters can be null.
	 *
	 * @param name name for the new {@link User}.
	 * @param email email for the new {@link User}.
	 * @param password password for the new {@link User}.
	 * @param passwordCheck password entered a second time to detect mistakes when entering the password.
	 * @param cardID 10-digit code that must correspond to an  existing
	 * {@link canteen.user.admin.RegistrationLetter.RegistrationCode}.
	 */
	public RegistrationForm(String cardID, String name, String email, String password, String passwordCheck) {
		this.name = name;
		this.email = email;
		this.password = password;
		this.cardID = cardID;
		this.passwordCheck = passwordCheck;
		this.role = "USER";
	}

	/**
	 * Check if both entered passwords are matching to detect mistakes when entering the password.
	 *
	 * @return true, when the passwords match, false, when they don't match
	 */
	@AssertTrue(message = "The passwords don't match.")
	public boolean isPasswordMatching() {
		if (password == null) {
			return false;
		}
		if (passwordCheck == null) {
			return true;
		}

		return password.equals(passwordCheck);
	}

	/**
	 * @return the second entered password
	 */
	public String getPasswordCheck() {
		return passwordCheck;
	}

	/**
	 * Set the second password for detecting mistakes when entering the password.
	 *
	 * @param passwordCheck the second entered password
	 */
	public void setPasswordCheck(String passwordCheck) {
		this.passwordCheck = passwordCheck;
	}


	/**
	 * Returns the card ID.
	 *
	 * @return The card ID string
	 */
	public String getCardID() { return cardID; }

	/**
	 * Sets the card ID.
	 *
	 * @param cardID The card ID to set
	 */
	public void setCardID(String cardID) { this.cardID = cardID; }

	/**
	 * Returns the user's name.
	 *
	 * @return The name string
	 */
	public String getName() { return name; }

	/**
	 * Sets the user's name.
	 *
	 * @param name The name to set
	 */
	public void setName(String name) { this.name = name; }

	/**
	 * Returns the email address.
	 *
	 * @return The email string
	 */
	public String getEmail() { return email; }

	/**
	 * Sets the email address.
	 *
	 * @param email The email to set
	 */
	public void setEmail(String email) { this.email = email; }


	/**
	 * Returns the password.
	 *
	 * @return The password string
	 */
	public String getPassword() { return password; }

	/**
	 * Sets the password.
	 *
	 * @param password The password to set
	 */
	public void setPassword(String password) { this.password = password; }


	/**
	 * Returns the card password (password associated with the registration code).
	 *
	 * @return The card password string
	 */
	public String getCardPassword() {
		return cardPassword;
	}


	/**
	 * Sets the card password.
	 *
	 * @param cardPassword The card password to set
	 */
	public void setCardPassword(String cardPassword) {
		this.cardPassword = cardPassword;
	}


	/**
	 * Returns the user role.
	 *
	 * @return The role string
	 */
	public String getRole() {
		return role;
	}


	/**
	 * Sets the user role.
	 *
	 * @param role The role to set
	 */
	public void setRole(String role) {
		this.role = role;
	}
}