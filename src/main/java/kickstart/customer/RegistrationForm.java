package kickstart.customer;

import jakarta.validation.constraints.NotEmpty;

public class RegistrationForm {
	private final @NotEmpty String name, email, password;

	public RegistrationForm(String name, String email, String password) {
		this.name = name;
		this.email = email;
		this.password = password;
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
}
