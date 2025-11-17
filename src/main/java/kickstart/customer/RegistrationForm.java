package kickstart.customer;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotEmpty;

public class RegistrationForm {
	private @NotEmpty String cardID, name, email, password, passwordCheck;



	public RegistrationForm() {

	}

	public RegistrationForm(String cardID, String name, String email, String password) {
		this.name = name;
		this.email = email;
		this.password = password;
		this.cardID = cardID;

	}

	public RegistrationForm(String cardID, String name, String email, String password, String passwordCheck) {
		this.name = name;
		this.email = email;
		this.password = password;
		this.cardID = cardID;
		this.passwordCheck = passwordCheck;
	}

	//2 mal passwort eingeben und muss übereinstimmen
	@AssertTrue(message = "Die Passwörter stimmen nicht überein.")
	public boolean isPasswordMatching() {
		if (password == null) return false;
		if (passwordCheck == null) return true;

		return password.equals(passwordCheck);
	}

	public String getPasswordCheck() {
		return passwordCheck;
	}

	public void setPasswordCheck(String passwordCheck) {
		this.passwordCheck = passwordCheck;
	}


	public String getCardID() { return cardID; }
	public void setCardID(String cardID) { this.cardID = cardID; }

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }

	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }

	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }
}
