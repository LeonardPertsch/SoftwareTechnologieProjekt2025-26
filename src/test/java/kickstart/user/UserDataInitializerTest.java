package kickstart.user;

import org.junit.jupiter.api.Test;
import kickstart.customer.RegistrationForm;
import org.mockito.ArgumentCaptor;

import static org.mockito.Mockito.*;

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

		assert form.getName().equals("Iain Müller");
		assert form.getEmail().equals("iain.mueller@gmail.com");
		assert form.getPassword().equals("123");
		assert form.getCardID().equals("0123456789");

	}

}
