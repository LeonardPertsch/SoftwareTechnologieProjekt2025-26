package canteen.user;

import canteen.user.admin.RegistrationLetter.RegistrationCode;
import canteen.user.admin.RegistrationLetter.RegistrationCodeRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.AuthenticationManagement;
import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.context.annotation.ComponentScan;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
	controllers = UserController.class,
	excludeFilters = @ComponentScan.Filter(
		pattern = "org.salespointframework.*",
		type = org.springframework.context.annotation.FilterType.REGEX
	)
)
public class UserControllerTest {

	@Autowired
	MockMvc mvc; // virtueller Browser der HTTP Requests ausführt GET, POST, usw...

	@MockBean
	UserManagement userManagement;

	@MockBean
	RegistrationCodeRepository registrationCodeRepository;

	@Test
	void getRegisterReturnsRegisterView () throws Exception {
		// GIVEN (keine, ruft einfach Seite auf)

		// WHEN + THEN
		mvc.perform(get("/register"))
			.andExpect(status().isOk())
			.andExpect(view().name("register"));
	}

	// TODO: enable and get working
	@Disabled
	@Test
	void postRegistrationCreatesUserAndRedirects ()  throws Exception {
		// GIVEN
		String cardID = "1234567890";
		String cardPassword = "aaaaaa";

		// Create a mock RegistrationCode with the correct password
		RegistrationCode mockRegistrationCode = new RegistrationCode(cardID, cardPassword);

		// Mock the repository to return the registration code
		when(registrationCodeRepository.existsByCode(cardID)).thenReturn(true);
		when(registrationCodeRepository.findByCode(cardID)).thenReturn(Optional.of(mockRegistrationCode));

		var form = new RegistrationForm();
		form.setName("TestName");
		form.setEmail("Test@test.de");
		form.setPassword("TestPassword");
		form.setPasswordCheck("TestPassword");
		form.setCardID(cardID);
		form.setCardPassword(cardPassword);

		when(userManagement.createUser(any(RegistrationForm.class))).thenReturn(null);

		// WHEN + THEN
		mvc.perform(
				post("/register")
					.param("name", form.getName())
					.param("email", form.getEmail())
					.param("cardID", form.getCardID())
					.param("cardPassword", form.getCardPassword())
					.param("password", form.getPassword())
					.param("passwordCheck", form.getPasswordCheck())
					.with(csrf())
			)
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/"))
			.andExpect(view().name("redirect:/"));;

		// Verify user was created
		verify(userManagement, times(1)).createUser(any(RegistrationForm.class));

		// Verify registration code was deleted after successful use
		verify(registrationCodeRepository, times(1)).deleteByCode(cardID);
	}
}