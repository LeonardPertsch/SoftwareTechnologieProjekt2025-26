package canteen.user;

import org.salespointframework.core.DataInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * A class used to automatically initialize the {@link UserRepository} with sample users.
 */
@Component
@Order(10)
@Profile("!test")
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

		// Create regular user Alice
		var aliceForm = new RegistrationForm("0123456789", "Alice", "alice@gmail.com", password, password);
		aliceForm.setCardPassword("bbbbbb");
		aliceForm.setRole("STUDENT");
		userManagement.createUser(aliceForm);

		// Create admin user
		var adminForm = new RegistrationForm("9876543210", "Admin User", "admin@weissbachkueche.de", password, password);

		userManagement.createAdmin(adminForm);

		// Create kitchen staff
		var staffForm = new RegistrationForm("1111111111", "Kitchen Staff", "kitchen.staff@weissbachkueche.de", password, password);

		userManagement.createStaff(staffForm);
	}
}
