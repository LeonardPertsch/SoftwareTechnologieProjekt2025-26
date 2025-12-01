package kickstart.user.admin.RegistrationLetter;

import jakarta.persistence.*;

/**
 * Represents a 10 digit card id that is needed to register as a new user and is unique for every {@link kickstart.user.User}.
 */
@Entity
@Table(name = "REGISTRATION_CODES")
public class RegistrationCode {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(unique = true)
	private String code;

	protected RegistrationCode() {}

	/**
	 * Creates a new {@link RegistrationCode}.
	 *
	 * @param code {@link String} containing the 10-digit number code.
	 */
	public RegistrationCode(String code) {
		if(code.length() != 10) throw new IllegalArgumentException("Failed to create registration code. code length must be 10 characters!");
		if(!code.codePoints().allMatch(Character::isDigit)) throw new IllegalArgumentException("Failed to create registration code. code must only contain digits!");

		this.code = code;
	}

	public Long getId() { return id; }
	public String getCode() { return code; }
}
