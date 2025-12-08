package kickstart.user;

import org.salespointframework.core.DataInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * A class used to automatically initialize the {@link UserRepository} with sample users.
 */
@Component
@Order(10)
public class UserDataInitializer implements DataInitializer {
	private static final Logger logger = LoggerFactory.getLogger(UserDataInitializer.class);

	private final UserManagement userManagement;

	UserDataInitializer(UserManagement userManagement) {
		this.userManagement = userManagement;
	}

	/**
	 * Called on program start.
	 * Initializes the {@link UserRepository} with some sample users.
	 */
	@Override
	public void initialize() {
		logger.info("Creating dummy users...");

		var password = "123";


		List.of(
				new RegistrationForm("0123456789","Alice", "alice@gmail.com", password)
		).forEach(userManagement::createUser);

		userManagement.createAdmin(
				new RegistrationForm("9876543210", "Admin User", "admin@weissbachkueche.de", password)
		);
		userManagement.createStaff(
			new RegistrationForm("1111111111", "Kitchen Staff", "kitchen.staff@weissbachkueche.de", password)
		);
	}
}
