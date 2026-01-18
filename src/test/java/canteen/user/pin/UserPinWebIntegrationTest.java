package canteen.user.pin;

import canteen.user.User;
import canteen.user.UserRepository;
import canteen.user.UserViewData;
import canteen.user.admin.RegistrationLetter.RegistrationCodeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.MethodParameter;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * AT0121 COLLECT FOOD WITH PIN (in 3 use limit)
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserPinWebIntegrationTest {

	private MockMvc mockMvc;

	@Autowired
	private UserViewData userViewData;

	@MockBean
	private UserRepository userRepository;

	@MockBean
	private UserAccountManagement userAccountManagement;

	@MockBean
	private RegistrationCodeRepository registrationCodeRepository;

	private UserAccount activeAccount;

	@BeforeEach
	void setUp() {
		HandlerMethodArgumentResolver loggedInResolver = new HandlerMethodArgumentResolver() {
			@Override
			public boolean supportsParameter(MethodParameter parameter) {
				return parameter.hasParameterAnnotation(org.salespointframework.useraccount.web.LoggedIn.class);
			}

			@Override
			public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer,
										  NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
				return Optional.ofNullable(activeAccount);
			}
		};

		this.mockMvc = MockMvcBuilders.standaloneSetup(userViewData)
			.setCustomArgumentResolvers(loggedInResolver)
			.build();
	}

	/**
	 * AT0121 COLLECT FOOD WITH PIN (in 3 use limit)
	 */
	@Test
	void testUserDataWithPin() throws Exception {
		activeAccount = mock(UserAccount.class);
		User alice = new User(activeAccount, "Alice");
		UserPin pin = new UserPin(alice, "12345");
		alice.assignPin(pin);

		when(userRepository.findByUserAccount(any())).thenReturn(Optional.of(alice));

		mockMvc.perform(get("/UserData"))
			.andExpect(status().isOk())
			.andExpect(view().name("userdata"))
			.andExpect(model().attribute("pin", "12345"));
	}

	/**
	 * AT0121 COLLECT FOOD WITH PIN (in 3 use limit)
	 */
	@Test
	void testUserDataWithoutPin() throws Exception {
		activeAccount = mock(UserAccount.class);
		User bob = new User(activeAccount, "Bob");

		when(userRepository.findByUserAccount(any())).thenReturn(Optional.of(bob));

		mockMvc.perform(get("/UserData"))
			.andExpect(status().isOk())
			.andExpect(view().name("userdata"))
			.andExpect(model().attributeDoesNotExist("pin"));
	}
}