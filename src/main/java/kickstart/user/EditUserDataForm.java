package kickstart.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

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

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}
}
