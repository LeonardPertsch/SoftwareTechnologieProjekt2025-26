package canteen.user;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.salespointframework.useraccount.AuthenticationManagement;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.security.test.context.support.WithMockUser;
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
 * AT0032 CHANGE PASSWORD
 */
@WebMvcTest(
	controllers = UserChangePasswordController.class,
	excludeFilters = @ComponentScan.Filter(
		type = FilterType.REGEX,
		pattern = "org\\.salespointframework\\.quantity\\.StringToQuantityConverter|org\\.salespointframework\\.support\\.JpaEntityConverter"
	)
)

public class UserChangePasswordControllerTest {
	@Autowired
	private MockMvc mockMvc;
	@MockBean
	private UserRepository userRepository;
	@MockBean
	private UserManagement userManagement;
	@MockBean
	private UserAccountManagement userAccountManagement;
	@MockBean
	private AuthenticationManagement authenticationManagement;

	private UserAccount userAccount;
	private User user;

	@BeforeEach
	void setup(){
		userAccount = mock(UserAccount.class);
		user = new User(userAccount, "Name", "CardId123");
	}

	/**
	 * AT0032 CHANGE PASSWORD
	 */
	@Test
	@WithMockUser(username = "Jack")
	void testChangePassword() throws Exception {
		when(userAccountManagement.findByUsername("Jack")).thenReturn(Optional.of(userAccount));
		when(authenticationManagement.getCurrentUser()).thenReturn(Optional.of(userAccount));
		when(userManagement.getUserRepository()).thenReturn(userRepository);
		when(userRepository.findByUserAccount(userAccount)).thenReturn(Optional.of(user));

		mockMvc.perform(get("/passwordchange"))
			.andExpect(status().isOk())
			.andExpect(view().name("passwordchange"))
			.andExpect(model().attributeExists("user"))
			.andExpect(model().attributeExists("changePasswordForm"));
	}

	/**
	 * AT0032 CHANGE PASSWORD
	 */
	@Test
	@WithMockUser(username = "user")
	void changepasswordSuccess() throws Exception {
		when(userAccountManagement.findByUsername("user")).thenReturn(Optional.of(userAccount));
		when(authenticationManagement.getCurrentUser()).thenReturn(Optional.of(userAccount));
		when(userManagement.getUserRepository()).thenReturn(userRepository);
		when(userRepository.findByUserAccount(any())).thenReturn(Optional.of(user));
		when(userManagement.isPasswordCorrect(any(),anyString())).thenReturn(false);
		mockMvc.perform(post("/passwordchange")
				.param("newPassword", "123!")
				.param("newPasswordCheck", "123!")
				.with(csrf()))

			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/UserData"));

		verify(userManagement).changeUserPassword(any(),any());
	}

	/**
	 * AT0032 CHANGE PASSWORD
	 */
	@Test
	@WithMockUser(username = "user")
	void changepasswordFail() throws Exception {
		when(userAccountManagement.findByUsername("user")).thenReturn(Optional.of(userAccount));
		when(authenticationManagement.getCurrentUser()).thenReturn(Optional.of(userAccount));
		when(userManagement.getUserRepository()).thenReturn(userRepository);
		when(userRepository.findByUserAccount(any())).thenReturn(Optional.of(user));

		mockMvc.perform(post("/passwordchange")
		.param("newPassword", "123!")
		.param("newPasswordCheck", "567!")
				.with(csrf()))

				.andExpect(view().name("passwordchange"))
			.andExpect(model().hasErrors());
	}

	/**
	 * AT0032 CHANGE PASSWORD
	 */
	@Test
	@WithMockUser(username = "user")
	void changepasswordSameAsBefore() throws Exception {
		when(userAccountManagement.findByUsername("user")).thenReturn(Optional.of(userAccount));
		when(authenticationManagement.getCurrentUser()).thenReturn(Optional.of(userAccount));
		when(userManagement.getUserRepository()).thenReturn(userRepository);
		when(userRepository.findByUserAccount(any())).thenReturn(Optional.of(user));
		when(userManagement.isPasswordCorrect(any(),anyString())).thenReturn(true);
		mockMvc.perform(post("/passwordchange")
			.param("newPassword", "123!")
			.param("newPasswordCheck", "123!")
			.with(csrf()))
			.andExpect(view().name("passwordchange"))
			.andExpect(model().hasErrors());

	}

}
