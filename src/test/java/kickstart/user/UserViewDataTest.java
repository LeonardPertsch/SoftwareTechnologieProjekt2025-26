package kickstart.user;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

class UserViewDataTest {

	@Test
	void redirectsToLoginIfNoUserLoggedIn() {
		UserRepository repo = Mockito.mock(UserRepository.class);
		UserManagement management = Mockito.mock(UserManagement.class);
		UserViewData controller = new UserViewData(repo, management);

		Model model = new ConcurrentModel();
		var result = controller.ud(Optional.empty(), model);

		assertThat(result).isEqualTo("redirect:/login");
	}

	@Test
	void throwsExceptionIfUserNotFoundInRepository() {
		UserRepository repo = Mockito.mock(UserRepository.class);
		UserManagement management = Mockito.mock(UserManagement.class);
		UserViewData controller = new UserViewData(repo, management);

		UserAccount account = Mockito.mock(UserAccount.class);
		when(repo.findByUserAccount(account)).thenReturn(Optional.empty());

		Model model = new ConcurrentModel();

		IllegalStateException exception = assertThrows(IllegalStateException.class, ()->{
			controller.ud(Optional.of(account), model);
		});

		assertThat(exception.getMessage()).isEqualTo("Kein User für eingeloggten Account gefunden.");

//		try {
//			controller.ud(Optional.of(account), model);
//		} catch (IllegalStateException e) {
//			assertThat(e.getMessage()).contains("Kein User");
//		}
	}

	@Test
	void returnsUdViewWhenLoggedInUserExists() {
		UserRepository repo = Mockito.mock(UserRepository.class);
		UserManagement management = Mockito.mock(UserManagement.class);
		UserViewData controller = new UserViewData(repo, management);

		UserAccount account = Mockito.mock(UserAccount.class);
		User user = Mockito.mock(User.class);

		when(repo.findByUserAccount(account)).thenReturn(Optional.of(user));

		Model model = new ConcurrentModel();
		var result = controller.ud(Optional.of(account), model);

		assertThat(result).isEqualTo("userdata");
		assertThat(model.getAttribute("user")).isEqualTo(user);
	}
}
