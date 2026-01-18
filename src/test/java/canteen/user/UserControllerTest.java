package canteen.user;

import canteen.user.admin.RegistrationLetter.RegistrationCode;
import canteen.user.admin.RegistrationLetter.RegistrationCodeRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
/**
 * AT0010 LOGIN
 * AT0020 REGISTER SUCCESSFUL
 * AT0021 REGISTER UNSUCCESSFUL
*/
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

	@MockBean
	UserDetailsService userDetailsService;

	@MockBean
	PasswordEncoder passwordEncoder;



	/**
	 * AT0020 REGISTER SUCCESSFUL
	 */
	@Test
	void getRegisterReturnsRegisterView() throws Exception {
		// GIVEN (keine, ruft einfach Seite auf)

		// WHEN + THEN
		mvc.perform(get("/register"))
			.andExpect(status().isOk())
			.andExpect(view().name("register"));
	}

	/**
	 * AT0020 REGISTER SUCCESSFUL
	 * AT0010 LOGIN
	 */
	@Test
	void postRegistrationCreatesUserAndRedirects() throws Exception {
		// GIVEN
		String cardID = "1234567890";
		String cardPassword = "aaaaaa";

		// Create a mock RegistrationCode with the correct password
		RegistrationCode mockRegistrationCode = mock(RegistrationCode.class);
		when(mockRegistrationCode.getPassword()).thenReturn(cardPassword);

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

		// Ensure request.login() succeeds
		when(passwordEncoder.matches(any(), any())).thenReturn(true);
		var mockUserDetails = org.springframework.security.core.userdetails.User
			.withUsername(form.getEmail())
			.password("ignored")
			.roles("USER")
			.build();
		when(userDetailsService.loadUserByUsername(anyString())).thenReturn(mockUserDetails);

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
			.andExpect(view().name("redirect:/"));

		// Verify user was created
		verify(userManagement, times(1)).createUser(any(RegistrationForm.class));

		// Verify registration code was deleted after successful use
		verify(registrationCodeRepository, times(1)).deleteByCode(cardID);
	}

	/**
	 * AT0021 REGISTER UNSUCCESSFUL
	 */
	@Test
	void testRegisterPost_InvalidCardId() throws Exception {
		String invalidId = "INVALID_CODE";

		when(registrationCodeRepository.existsByCode(invalidId)).thenReturn(false);

		mvc.perform(post("/register")
				.param("cardID", invalidId)
				.param("cardPassword", "somePassword")
				.param("email", "test@test.com")
				.param("password", "GucluSifre123!")
				.param("passwordCheck", "GucluSifre123!")
				.param("name", "Test User")
				.with(csrf()))
			.andExpect(status().isOk())
			.andExpect(view().name("register"))
			.andExpect(model().attributeHasFieldErrorCode("registrationForm", "cardID", "register.invalid.cardID"));

		verify(userManagement, never()).createUser(any());
	}

	/**
	 * AT0021 REGISTER UNSUCCESSFUL
	 */
	@Test
	void testRegisterPost_WrongCardPassword() throws Exception {
		String validCardId = "CODE123";
		String correctPass = "REAL_PASS";
		String wrongPass = "WRONG_PASS";

		when(registrationCodeRepository.existsByCode(validCardId)).thenReturn(true);

		RegistrationCode mockCode = mock(RegistrationCode.class);
		when(mockCode.getPassword()).thenReturn(correctPass);
		when(registrationCodeRepository.findByCode(validCardId)).thenReturn(Optional.of(mockCode));

		mvc.perform(post("/register")
				.param("cardID", validCardId)
				.param("cardPassword", wrongPass)
				.param("email", "test@test.com")
				.param("password", "GucluSifre123!")
				.param("passwordCheck", "GucluSifre123!")
				.param("name", "Test User")
				.with(csrf()))
			.andExpect(status().isOk())
			.andExpect(view().name("register"))
			.andExpect(model().attributeHasFieldErrorCode("registrationForm", "cardPassword", "register.invalid.password"));

		verify(registrationCodeRepository, never()).deleteByCode(anyString());
	}

	/**
	 * AT0021 REGISTER UNSUCCESSFUL
	 */
	@Test
	void testRegisterPost_ValidationErrors() throws Exception {
		mvc.perform(post("/register")
				.with(csrf()))
			.andExpect(status().isOk())
			.andExpect(view().name("register"))
			.andExpect(model().attributeHasErrors("registrationForm"));

		verify(registrationCodeRepository, never()).existsByCode(anyString());
	}
}