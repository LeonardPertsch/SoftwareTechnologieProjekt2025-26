package canteen.user.admin.RegistrationLetter;

import jakarta.persistence.*;

/**
 * Represents a 10 digit card id that is needed to register as a new user and is unique for every {
 * @link canteen.user.User}.
 */
@Entity
@Table(name = "REGISTRATION_CODES")
public class RegistrationCode {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(unique = true)
	private String code;

	private String password;

	/**
	 * Default constructor for JPA. Should not be used directly.
	 */
	protected RegistrationCode() {}

	/**
	 * Creates a new {@link RegistrationCode}.
	 *
	 * @param code {@link String} containing the 10-digit number code.
	 */
	public RegistrationCode(String code, String password) {
		if(code.length() != 10) {
			throw new IllegalArgumentException(
				"Failed to create registration code. code length must be 10 characters!"
			);
		}
		if(!code.codePoints().allMatch(Character::isDigit)) {
			throw new IllegalArgumentException("Failed to create registration code. code must only contain digits!");
		}
		if(password == null || password.isEmpty()) {
			throw new IllegalArgumentException("Password cannot be null or empty!");
		}

		this.code = code;
		this.password = password;
	}

	/**
	 * Returns the unique database ID of this registration code.
	 *
	 * @return The database ID
	 */
	public Long getId() { return id; }

	/**
	 * Returns the 10-digit registration code string.
	 *
	 * @return The registration code
	 */
	public String getCode() { return code; }

	/**
	 * Returns the password associated with this registration code.
	 *
	 * @return The password string
	 */
	public String getPassword() {
		return password;
	}
}
