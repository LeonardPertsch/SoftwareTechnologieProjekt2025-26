package kickstart.user;

import kickstart.customer.RegistrationForm;
import org.salespointframework.core.DataInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Order(10)
public class UserDataInitializer implements DataInitializer {
	private static final Logger logger = LoggerFactory.getLogger(UserDataInitializer.class);

	private final UserManagement userManagement;

	UserDataInitializer(UserManagement userManagement) {
		this.userManagement = userManagement;
	}

	@Override
	public void initialize() {
		logger.info("Creating dummy users...");

		var password = "123";


		List.of(
				new RegistrationForm("0123456789","Iain Müller", "iain.mueller@gmail.com", password)
		).forEach(userManagement::createUser);

		userManagement.createAdmin(
				new RegistrationForm("9876543210", "Admin User", "admin@gmail.com", password)
		);
	}
}
