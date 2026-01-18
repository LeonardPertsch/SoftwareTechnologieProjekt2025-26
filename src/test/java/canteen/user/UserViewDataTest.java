package canteen.user;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement; // Import hinzugefügt
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

/**
 * AT0011 LOGOUT
 * AT0030 USER SHOW PROFILE
 * AT0031 UNAUTHENTICATED USER TRY OPEN PROFILE
 * AT0033 USER CHANGES PROFILE DATA
 */
class UserViewDataTest {

	/**
	 * AT0031 UNAUTHENTICATED USER TRY OPEN PROFILE
	 */
	@Test
	void redirectsToLoginIfNoUserLoggedIn() {
		UserRepository repo = mock(UserRepository.class);
		UserManagement management = mock(UserManagement.class);
		UserAccountManagement accMgmt = mock(UserAccountManagement.class); // Mock erstellt

		UserViewData controller = new UserViewData(repo, management, accMgmt); // Konstruktor angepasst

		Model model = new ConcurrentModel();
		var result = controller.ud(Optional.empty(), model);

		assertThat(result).isEqualTo("redirect:/login");
	}

	/**
	 * AT0030 USER SHOW PROFILE
	 */
	@Test
	void throwsExceptionIfUserNotFoundInRepository() {
		UserRepository repo = mock(UserRepository.class);
		UserManagement management = mock(UserManagement.class);
		UserAccountManagement accMgmt = mock(UserAccountManagement.class); // Mock erstellt

		UserViewData controller = new UserViewData(repo, management, accMgmt); // Konstruktor angepasst

		UserAccount account = mock(UserAccount.class);
		when(repo.findByUserAccount(account)).thenReturn(Optional.empty());

		Model model = new ConcurrentModel();

		IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
			controller.ud(Optional.of(account), model);
		});

		assertThat(exception.getMessage()).isEqualTo("Kein User für eingeloggten Account gefunden.");
	}

	/**
	 * AT0030 USER SHOW PROFILE
	 */
	@Test
	void returnsUdViewWhenLoggedInUserExists() {
		UserRepository repo = mock(UserRepository.class);
		UserManagement management = mock(UserManagement.class);
		UserAccountManagement accMgmt = mock(UserAccountManagement.class); // Mock erstellt

		UserViewData controller = new UserViewData(repo, management, accMgmt); // Konstruktor angepasst

		UserAccount account = mock(UserAccount.class);
		User user = mock(User.class);

		when(repo.findByUserAccount(account)).thenReturn(Optional.of(user));

		Model model = new ConcurrentModel();
		var result = controller.ud(Optional.of(account), model);

		assertThat(result).isEqualTo("userdata");
		assertThat(model.getAttribute("user")).isEqualTo(user);
	}

	/**
	 * AT0011 LOGOUT
	 * AT0033 USER CHANGES PROFILE DATA
	 */
	@Test
	void redirectsToLoginWhenEmailIsChanged() throws Exception {
		UserRepository repo = mock(UserRepository.class);
		UserManagement management = mock(UserManagement.class);
		UserAccountManagement accMgmt = mock(UserAccountManagement.class); // Mock erstellt

		UserViewData controller = new UserViewData(repo, management, accMgmt); // Konstruktor angepasst

		UserAccount account = mock(UserAccount.class);
		User user = mock(User.class);
		HttpServletRequest request = mock(HttpServletRequest.class);
		HttpServletResponse response = mock(HttpServletResponse.class);

		EditUserDataForm form = new EditUserDataForm("Max", "neu@test.de", "USER");

		when(account.getUsername()).thenReturn("alt@test.de");
		when(repo.findByUserAccount(account)).thenReturn(Optional.of(user));
		when(request.getSession()).thenReturn(mock(jakarta.servlet.http.HttpSession.class));

		// Da wir prüfen wollen, ob die E-Mail geändert werden kann,
		// darf accMgmt.findByUsername hier Optional.empty() liefern (Standard bei Mocks)

		String result = controller.udEditApply(form, Optional.of(account), mock(org.springframework.validation.Errors.class), new ConcurrentModel(), request, response);

		assertThat(result).isEqualTo("redirect:/login?emailChanged=true");
		verify(request).logout();
	}
}