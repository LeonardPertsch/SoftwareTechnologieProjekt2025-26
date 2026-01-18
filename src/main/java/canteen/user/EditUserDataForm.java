package canteen.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;

/**
 * Stores the data that is inputted when a {@link User} changes their user data or the old data for unchanged fields.
 */
public class EditUserDataForm {
	@NotEmpty
	private String username;
	@Email
	private String email;

	private String role;

	/**
	 * Creates an edit user data form from the given parameters.
	 *
	 * @param username new (or old) username of the {@link User}.
	 * @param email new (or old) email of the {@link User}.
	 * @param role new (or old) role of the {@link User}.
	 */
	public EditUserDataForm(@NotEmpty String username, @Email String email, String role) {
		this.username = username;
		this.email = email;
		this.role = role;
	}

	/**
	 * Returns the username.
	 *
	 * @return The username string
	 */
	public String getUsername() {
		return username;
	}

	/**
	 * Sets the username.
	 *
	 * @param username The username to set
	 */
	public void setUsername(String username) {
		this.username = username;
	}

	/**
	 * Returns the email address.
	 *
	 * @return The email string
	 */
	public String getEmail() {
		return email;
	}

	/**
	 * Sets the email address.
	 *
	 * @param email The email to set
	 */
	public void setEmail(String email) {
		this.email = email;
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
