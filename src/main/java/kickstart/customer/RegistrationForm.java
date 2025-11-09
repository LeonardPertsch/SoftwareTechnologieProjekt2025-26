package kickstart.customer;

import jakarta.validation.constraints.NotEmpty;

public class RegistrationForm {
	private final @NotEmpty String cardID, name, email, password;

	public RegistrationForm(String cardID, String name, String email, String password) {
		this.name = name;
		this.email = email;
		this.password = password;
		this.cardID = cardID;
	}

	public String getName() {
		return name;
	}

	public String getEmail() {
		return email;
	}

	public String getPassword() {
		return password;
	}

	public String getCardID() {
		return cardID;
	}
}
