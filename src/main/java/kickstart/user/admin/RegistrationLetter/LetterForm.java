package kickstart.user.admin.RegistrationLetter;

import jakarta.validation.constraints.AssertFalse;
import jakarta.validation.constraints.NotEmpty;

public class LetterForm {

	@NotEmpty
	private String cardID, firstName, name;
	@NotEmpty
	private String password;

	public LetterForm(){}
	public LetterForm(String cardID, String firstName, String name, String password) {
		this.cardID = cardID;
		this.firstName = firstName;
		this.name = name;
		this.password = password;
	}

	@AssertFalse(message = "The card Id already exists!")
	public boolean cardIdExists(RegistrationCodeRepository registrationCodeRepository) {
		return registrationCodeRepository.existsByCode(cardID);
	}

	public String getFirstName() {
		return firstName;
	}
	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getCardID() { return cardID; }
	public void setCardID(String cardID) { this.cardID = cardID; }

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }

	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }
}
