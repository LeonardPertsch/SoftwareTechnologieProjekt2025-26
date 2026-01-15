package canteen.user;

import canteen.user.pin.UserPin;
import canteen.user.pin.UserPinService;
import jakarta.validation.Valid;
import canteen.user.admin.RegistrationLetter.RegistrationCodeRepository;
import jakarta.transaction.Transactional;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;

import java.util.Optional;

/**
 * Manages {@link User} objects, providing functionality to create new users with different roles
 */
@Service
@Transactional
public class UserManagement {

	public static final Role USER_ROLE = Role.of("USER");
	public static final Role KITCHEN_STAFF_ROLE = Role.of("KITCHEN_STAFF");
	public static final Role ADMIN_ROLE = Role.of("ADMIN");

	/* specific user roles, inherits user-rights*/
	public static final Role STUDENT = Role.of("STUDENT");
	public static final Role EMPLOYEE = Role.of("EMPLOYEE");
	public static final Role EXTERNAL = Role.of("EXTERNAL");


	private final UserAccountManagement userAccountManagement;
	private final UserRepository userRepository;
	private final UserPinService userPinService;
	private final RegistrationCodeRepository registrationCodeRepository;

	private final PasswordEncoder passwordEncoder;

	/**
	 * Creates a UserManagement object.
	 *
	 * @param userRepository {@link UserRepository} storing the users
	 * @param userAccountManagement {@link UserAccountManagement} providing management functions for {@link UserAccount} objects
	 * @param registrationCodeRepository {@link RegistrationCodeRepository} storing registration codes(equivalent to card ids) for registering new users
	 */
	UserManagement(
		UserRepository userRepository,
		UserAccountManagement userAccountManagement,
		RegistrationCodeRepository registrationCodeRepository,
		UserPinService userPinService,
		PasswordEncoder passwordEncoder
	) {
		this.userAccountManagement = userAccountManagement;
		this.userRepository = userRepository;
		this.registrationCodeRepository = registrationCodeRepository;
		this.passwordEncoder = passwordEncoder;
		this.userPinService = userPinService;

	}

	/**
	 * @param email {@link String} containing an email address for which the corresponding user should be found
	 * @return true, if a user with that email address exists. false, if no user with that email exists
	 */
	public boolean existsByEmail(String email) {
		return userAccountManagement.findByUsername(email).isPresent();
	}

	public boolean isPasswordCorrect(UserAccount userAccount, String rawPassword) {
		return passwordEncoder.matches(rawPassword, String.valueOf(userAccount.getPassword()));
	}

		/**
		 * Checks if a password matches the stored password of a user account.
		 *
		 * @param userAccount The {@link UserAccount} to check
		 * @param rawPassword The plaintext password to verify
		 * @return true if the password matches, false otherwise
		 */
		public boolean isPasswordCorrect(UserAccount userAccount, String rawPassword) {
			return passwordEncoder.matches(rawPassword, String.valueOf(userAccount.getPassword()));
		}

	/**
	 * Creates a new {@link User} with the USER role from a {@link RegistrationForm}.
	 *
	 * @param form {@link RegistrationForm} containing all relevant data for creating the user
	 * @return the created {@link User} object
	 */
	public User createUser(RegistrationForm form) {
		var password = Password.UnencryptedPassword.of(form.getPassword());

		// Bestimme die Rolle aus dem Formular
		Role selectedRole = Role.of(form.getRole());

		var userAccount = userAccountManagement.create(form.getEmail(), password, selectedRole);

		registrationCodeRepository.deleteByCode(form.getCardID());

		User user = new User(userAccount, form.getName(), form.getCardID());
		user = userRepository.save(user);

		UserPin userPin = userPinService.createForUser(user);
		user.assignPin(userPin);

		return user;
	}

	/**
	 * Creates a new {@link User} with the KITCHEN_STAFF role from a {@link RegistrationForm}.
	 *
	 * @param form {@link RegistrationForm} containing all relevant data for creating the user
	 * @return the created kitchen staff {@link User} object
	 */
	public User createStaff(RegistrationForm form) {

		var password = Password.UnencryptedPassword.of(form.getPassword());
		var userAccount = userAccountManagement.create(form.getEmail(), password, KITCHEN_STAFF_ROLE);

		registrationCodeRepository.deleteByCode(form.getCardID());
		return userRepository.save(new User(userAccount, form.getName(), form.getCardID()));
	}

	/**
	 * Creates a new {@link User} with the ADMIN role from a {@link RegistrationForm}.
	 *
	 * @param form {@link RegistrationForm} containing all relevant data for creating the user
	 * @return the created admin {@link User} object
	 */
	public User createAdmin(RegistrationForm form) {
		var password = Password.UnencryptedPassword.of(form.getPassword());
		var userAccount = userAccountManagement.create(form.getEmail(), password, ADMIN_ROLE);

		registrationCodeRepository.deleteByCode(form.getCardID());
		return userRepository.save(new User(userAccount, form.getName(), form.getCardID()));
	}

	/**
	 * Returns the corresponding {@link User} to the given {@link UserAccount} if one exists.
	 *
	 * @param userAccount {@link UserAccount} for which the corresponding {@link User} should be found
	 * @return {@link Optional} of type {@link User} containing the user if a user has been found for the userAccount
	 */
	public Optional<User> findUser(UserAccount userAccount) {
		return userRepository.findByUserAccount(userAccount);
	}

	public void changeUserPassword(@Valid ChangePasswordForm form, @LoggedIn Optional<UserAccount> account) {
		if(account.isPresent()) {
			var newPassword = Password.UnencryptedPassword.of(form.getNewPassword());
			userAccountManagement.changePassword(account.get(), newPassword);
		}
		/**
		 * Changes the password of a user account.
		 *
		 * @param form {@link ChangePasswordForm} containing the new password
		 * @param account {@link Optional} containing the {@link UserAccount} whose password should be changed
		 */
		public void changeUserPassword(@Valid ChangePasswordForm form, @LoggedIn Optional<UserAccount> account) {
			if(account.isPresent()) {
				var newPassword = Password.UnencryptedPassword.of(form.getNewPassword());
				userAccountManagement.changePassword(account.get(), newPassword);
			}

	}

	public void saveUserAccount(UserAccount userAccount) {
		userAccountManagement.save(userAccount);
	}
		/**
		 * Saves changes to a user account.
		 *
		 * @param userAccount The {@link UserAccount} to save
		 */
		public void saveUserAccount(UserAccount userAccount) {
			userAccountManagement.save(userAccount);
		}

	public UserRepository getUserRepository() {
		return userRepository;
	}
}

		/**
		 * Returns the user repository.
		 *
		 * @return The {@link UserRepository}
		 */
		public UserRepository getUserRepository() {
			return userRepository;
		}
	}
