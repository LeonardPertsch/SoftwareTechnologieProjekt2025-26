package canteen.user;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Optional;
import org.salespointframework.useraccount.UserAccountManagement;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class UserViewDataTest {

	/**
	 * AKZEPTANZTESTFALL 1: Zugriffsschutz für unangemeldete Nutzer
	 * ----------------------------------------------------------
	 * GIVEN: Ein nicht eingeloggter Besucher
	 * WHEN: Der Besucher versucht die Seite "/UserData" aufzurufen
	 * THEN: Das System leitet den Besucher zur Login-Seite weiter
	 */
	@Test
	void redirectsToLoginIfNoUserLoggedIn() {
		UserRepository repo = mock(UserRepository.class);
		UserManagement management = mock(UserManagement.class);
		UserAccountManagement accountManagement = mock(UserAccountManagement.class);
		UserViewData controller = new UserViewData(repo, management, accountManagement);

		Model model = new ConcurrentModel();
		var result = controller.ud(Optional.empty(), model);

		assertThat(result).isEqualTo("redirect:/login");
	}

	@Test
	void throwsExceptionIfUserNotFoundInRepository() {
		UserRepository repo = mock(UserRepository.class);
		UserManagement management = mock(UserManagement.class);
		UserAccountManagement accountManagement = mock(UserAccountManagement.class);
		UserViewData controller = new UserViewData(repo, management, accountManagement);

		UserAccount account = mock(UserAccount.class);
		when(repo.findByUserAccount(account)).thenReturn(Optional.empty());

		Model model = new ConcurrentModel();

		IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
			controller.ud(Optional.of(account), model);
		});

		assertThat(exception.getMessage()).isEqualTo("Kein User für eingeloggten Account gefunden.");
	}

	/**
	 * AKZEPTANZTESTFALL 2: Profilanzeige für angemeldete Nutzer
	 * ---------------------------------------------------------
	 * GIVEN: Ein registrierter Nutzer ist eingeloggt
	 * WHEN: Der Nutzer seine Profildaten aufruft
	 * THEN: Die Seite "userdata" wird geladen
	 * AND: Die korrekten Nutzerdaten werden im Formular angezeigt
	 */
	@Test
	void returnsUdViewWhenLoggedInUserExists() {
		UserRepository repo = mock(UserRepository.class);
		UserManagement management = mock(UserManagement.class);
		UserAccountManagement accountManagement = mock(UserAccountManagement.class);
		UserViewData controller = new UserViewData(repo, management, accountManagement);

		UserAccount account = mock(UserAccount.class);
		User user = mock(User.class);

		when(repo.findByUserAccount(account)).thenReturn(Optional.of(user));

		Model model = new ConcurrentModel();
		var result = controller.ud(Optional.of(account), model);

		assertThat(result).isEqualTo("userdata");
		assertThat(model.getAttribute("user")).isEqualTo(user);
	}

	/**
	 * AKZEPTANZTESTFALL 3: Sicherheits-Logout nach E-Mail-Änderung
	 * ------------------------------------------------------------
	 * GIVEN: Ein eingeloggter Nutzer mit der E-Mail "alt@test.de"
	 * WHEN: Der Nutzer seine E-Mail in "neu@test.de" ändert und speichert
	 * THEN: Der Nutzer wird aus Sicherheitsgründen automatisch ausgeloggt
	 * AND: Er wird zur Login-Seite mit der Bestätigung "?emailChanged=true" geleitet
	 */
	@Test
	void redirectsToLoginWhenEmailIsChanged() throws Exception {
		UserRepository repo = mock(UserRepository.class);
		UserManagement management = mock(UserManagement.class);
		UserAccountManagement accountManagement = mock(UserAccountManagement.class);
		UserViewData controller = new UserViewData(repo, management, accountManagement);

		UserAccount account = mock(UserAccount.class);
		User user = mock(User.class);
		HttpServletRequest request = mock(HttpServletRequest.class);
		HttpServletResponse response = mock(HttpServletResponse.class);
		
		EditUserDataForm form = new EditUserDataForm("Max", "neu@test.de", "USER");

		when(account.getUsername()).thenReturn("alt@test.de");
		when(repo.findByUserAccount(account)).thenReturn(Optional.of(user));
		when(request.getSession()).thenReturn(mock(jakarta.servlet.http.HttpSession.class));
		when(accountManagement.findByUsername("neu@test.de")).thenReturn(Optional.empty());

		// Act
		String result = controller.udEditApply(form, Optional.of(account), mock(org.springframework.validation.Errors.class), new ConcurrentModel(), request, response);

		// Assert
		assertThat(result).isEqualTo("redirect:/login?emailChanged=true");
		verify(request).logout();
	}
}
