package canteen.user.admin.RegistrationLetter;
import jakarta.validation.constraints.NotEmpty;

/**
 * Form object for registration letter data containing card ID and password.
 */
public class LetterForm {

	@NotEmpty
	private String cardID, password;
	/**
	 * Default constructor creating an empty LetterForm.
	 */
	public LetterForm(){}

	/**
	 * Creates a LetterForm with the specified card ID and password.
	 *
	 * @param cardID The 10-digit card ID for registration
	 * @param password The password associated with the card ID
	 */
	public LetterForm(String cardID, String password) {
		this.cardID = cardID;
		this.password = password;
	}


	/**
	 * Returns the card ID.
	 *
	 * @return The card ID string
	 */
	public String getCardID() {
		return cardID;
	}


	/**
	 * Sets the card ID.
	 *
	 * @param cardID The card ID to set
	 */
	public void setCardID(String cardID) {
		this.cardID = cardID;
	}


	/**
	 * Returns the password.
	 *
	 * @return The password string
	 */
	public String getPassword() {
		return password;
	}

	/**
	 * Sets the password.
	 *
	 * @param password The password to set
	 */
	public void setPassword(String password) {
		this.password = password;
	}
}