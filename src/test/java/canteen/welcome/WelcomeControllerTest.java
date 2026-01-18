package canteen.welcome;

import canteen.user.UserManagement;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.salespointframework.useraccount.AuthenticationManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;
import java.util.stream.Stream;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * AT0030 PROFILE COMPLETION
 */
@WebMvcTest(
	controllers = WelcomeController.class,
	excludeFilters = @ComponentScan.Filter(
		type = FilterType.REGEX,
		pattern = "org\\.salespointframework\\.quantity\\.StringToQuantityConverter|org\\.salespointframework\\.support\\.JpaEntityConverter"	)
)
public class WelcomeControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private UserAccountManagement userAccountManagement;

	@MockBean
	private UserManagement userManagement;

	@MockBean
	private AuthenticationManagement authenticationManagement;

	static Stream<Role> provideRolesForCompletion(){
		return Stream.of(UserManagement.STUDENT, UserManagement.EXTERNAL, UserManagement.EMPLOYEE);
	}

	/**
	 * AT0030 PROFILE COMPLETION
	 */
	@Test
	@WithMockUser(username = "hans")
	void testNeedsProfileCompletion() throws Exception {
		UserAccount testUser = mock(UserAccount.class);
		when(testUser.hasRole(UserManagement.USER_ROLE)).thenReturn(true);
		when(testUser.hasRole(UserManagement.STUDENT)).thenReturn(false);
		when(testUser.hasRole(UserManagement.EMPLOYEE)).thenReturn(false);
		when(testUser.hasRole(UserManagement.EXTERNAL)).thenReturn(false);

		when(authenticationManagement.getCurrentUser()).thenReturn(Optional.of(testUser));
		mockMvc.perform(get("/"))
			.andExpect(status().isOk())
			.andExpect(view().name("home"))
			.andExpect(model().attribute("needsProfileCompletion", true));
	}

	/**
	 * AT0030 PROFILE COMPLETION
	 */
	@ParameterizedTest
	@MethodSource("provideRolesForCompletion")
	@WithMockUser(username = "testuser")
	void testProfileIsComplete(Role roleToCheck) throws Exception {

		UserAccount testUser = mock(UserAccount.class);
		when(authenticationManagement.getCurrentUser()).thenReturn(Optional.of(testUser));

		when(testUser.hasRole(UserManagement.USER_ROLE)).thenReturn(true);
		when(testUser.hasRole(roleToCheck)).thenReturn(true);

		mockMvc.perform(get("/"))
			.andExpect(model().attribute("needsProfileCompletion", false));
	}

	/**
	 *kein AT
	 */
	@Test
	void testGuestAccess() throws Exception {
		mockMvc.perform(get("/"))
			.andExpect(status().isOk())
			.andExpect(view().name("home"))
			.andExpect(model().attributeDoesNotExist("needsProfileCompletion"));
	}
}