package canteen.user;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.mockito.Mockito.*;

/**
 * kein AT
 */
public class UserDataInitializerTest {

	@Test
	void initializeCreatesExpectedUser() {
		// GIVEN
		var userManagement = mock(UserManagement.class);
		var initializer = new UserDataInitializer(userManagement);

		// WHEN
		initializer.initialize();

		// THEN
		var captor = ArgumentCaptor.forClass(RegistrationForm.class);
		verify(userManagement, times(1)).createUser(captor.capture());

		var form = captor.getValue();

		assert form.getName().equals("Alice");
		assert form.getEmail().equals("alice@gmail.com");
		assert form.getPassword().equals("123");
		assert form.getCardID().equals("0123456789");
		assert form.getCardPassword().equals("bbbbbb");

	}

}