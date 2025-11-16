package kickstart.user;

import kickstart.admin.RegistrationLetter.RegistrationCodeRepository;
import kickstart.customer.RegistrationForm;
import jakarta.transaction.Transactional;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.stereotype.Service;
import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;

import java.util.Optional;

@Service
@Transactional
public class UserManagement {

	public static final Role USER_ROLE = Role.of("USER");
	public static final Role ADMIN_ROLE = Role.of("ADMIN");

	private final UserAccountManagement userAccountManagement;
	private final UserRepository userRepository;
	private final RegistrationCodeRepository registrationCodeRepository;

	UserManagement(
		UserRepository userRepository,
		UserAccountManagement userAccountManagement,
		RegistrationCodeRepository registrationCodeRepository
	) {
		this.userAccountManagement = userAccountManagement;
		this.userRepository = userRepository;
		this.registrationCodeRepository = registrationCodeRepository;
	}

	//keine wirkliche Bedeutung gerade, brauchte es aber mal zur absicherung
	public boolean existsByEmail(String email) {
		return userAccountManagement.findByUsername(email).isPresent();
	}

	public User createUser(RegistrationForm form) {

		var password = Password.UnencryptedPassword.of(form.getPassword());
		var userAccount = userAccountManagement.create(form.getEmail(), password, USER_ROLE);

		registrationCodeRepository.deleteByCode(form.getCardID());
		return userRepository.save(new User(userAccount, form.getName(), form.getCardID()));
	}

	public User createAdmin(RegistrationForm form) {
		var password = Password.UnencryptedPassword.of(form.getPassword());
		var userAccount = userAccountManagement.create(form.getEmail(), password, ADMIN_ROLE);
		return userRepository.save(new User(userAccount, form.getName()));
	}

	public Optional<User> findUser(UserAccount userAccount) {
		return userRepository.findByUserAccount(userAccount);
	}

}
