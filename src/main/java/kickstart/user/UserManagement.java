package kickstart.user;

import kickstart.customer.RegistrationForm;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;

@Service
@Transactional
public class UserManagement {

	public static final Role USER_ROLE = Role.of("USER");

	private final UserAccountManagement userAccountManagement;
	private final UserRepository userRepository;

	UserManagement(UserRepository userRepository, UserAccountManagement userAccountManagement) {
		this.userAccountManagement = userAccountManagement;
		this.userRepository = userRepository;
	}

	public User createUser(RegistrationForm form) {
		var password = Password.UnencryptedPassword.of(form.getPassword());
		var userAccount = userAccountManagement.create(form.getEmail(), password, USER_ROLE);
		return userRepository.save(new User(userAccount, form.getName()));
	}
}
