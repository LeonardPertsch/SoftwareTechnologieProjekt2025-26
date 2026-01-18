package canteen.user;

import canteen.user.admin.RegistrationLetter.RegistrationCode;
import canteen.user.admin.RegistrationLetter.RegistrationCodeRepository;
import canteen.user.pin.UserPin;
import canteen.user.pin.UserPinService;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.*;

/**
 * AT0010 LOGIN
 * AT0020 VALID REGISTRATION
 * AT0021 FAILED REGISTRATION
 * AT0029 SHOW USER LIST
 * AT0032 CHANGE PASSWORD
 * AT0033 CHANGE EMAIL WITH AUTO LOGOUT
 */
public class UserManagementTest {

	@Test
	void createsUserAccountWhenCreatingAUser() {

		// GIVEN
		// User Repository returning users handed into save(...),
		UserRepository userRepository = mock(UserRepository.class);
		when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

		RegistrationCodeRepository registrationCodeRepository = mock(RegistrationCodeRepository.class);
		when(registrationCodeRepository.save(any(RegistrationCode.class))).thenAnswer(inv -> inv.getArgument(0));

		// Account Manager
		UserAccountManagement uam = mock(UserAccountManagement.class);

		UserPinService userPinService = mock(UserPinService.class);
		UserPin pin = mock(UserPin.class);
		when(userPinService.createForUser(any())).thenReturn(pin);

		PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

		UserAccount ua = mock(UserAccount.class); // cannot Mock UserAccount,


		when(uam.create(any(), any(), any(Role.class))).thenReturn(ua);

		// WHEN
		// a registration Form is committed
		UserManagement sut = new UserManagement(userRepository, uam, registrationCodeRepository, userPinService, passwordEncoder);
		RegistrationForm form = new RegistrationForm("0123456789","TestName", "test@example.de", "TestPassword");
		User created = sut.createUser(form);

		// THEN
		verify(uam, times(1))
			.create(eq(form.getEmail()),
				eq(Password.UnencryptedPassword.of(form.getPassword())),
				eq(UserManagement.USER_ROLE));

		verify(userRepository, times(1)).save(any(User.class));

		assertThat(created).isNotNull();
	}
}