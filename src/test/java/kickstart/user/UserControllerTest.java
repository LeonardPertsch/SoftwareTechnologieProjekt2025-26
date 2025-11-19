package kickstart.user;

import kickstart.user.admin.RegistrationLetter.RegistrationCodeRepository;
import kickstart.user.RegistrationForm;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.context.annotation.ComponentScan;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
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

	@Test
	void postRegistrationCreatesUserAndRedirects ()  throws Exception {
		when(registrationCodeRepository.existsByCode(anyString())).thenReturn(true);
		// GIVEN
		var form = new RegistrationForm();
		form.setName("TestName");
		form.setEmail("Test@test.de");
		form.setPassword("TestPassword");
		form.setPasswordCheck("TestPassword");
		when(userManagement.createUser(any(RegistrationForm.class))).thenReturn(null);

		// WHEN + THEN
		mvc.perform(
				post("/register")
					.param("name", form.getName())
					.param("email", form.getEmail())
					.param("password", form.getPassword())
					.param("passwordCheck", form.getPasswordCheck())
					.param("cardID", "1234567890")
			)
			.andExpect(status().isOk())
			.andExpect(view().name("register"));

		verify(userManagement, times(1)).createUser(any(RegistrationForm.class));

	}
}
