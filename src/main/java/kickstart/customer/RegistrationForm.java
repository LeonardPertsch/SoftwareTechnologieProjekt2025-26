package kickstart.customer;

import jakarta.validation.constraints.NotEmpty;

public class RegistrationForm {
	private @NotEmpty String cardID, name, email, password;

	public RegistrationForm() {

	}

	public RegistrationForm(String cardID, String name, String email, String password) {
		this.name = name;
		this.email = email;
		this.password = password;
		this.cardID = cardID;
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
