package kickstart.user.admin.RegistrationLetter;

import jakarta.validation.constraints.NotEmpty;

public class LetterForm {

	@NotEmpty
	private String cardID, password;

	public LetterForm(){}

	public LetterForm(String cardID, String password) {
		this.cardID = cardID;
		this.password = password;
	}

	public String getCardID() {
		return cardID;
	}

	public void setCardID(String cardID) {
		this.cardID = cardID;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}
}