package canteen.user.admin.RegistrationLetter;

import org.salespointframework.core.DataInitializer;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * A class used to automatically initialize the {@link RegistrationCodeRepository} with sample codes.
 */
@Component
@Order(5)
public class RegistrationCodeDataInitializer implements DataInitializer {
	private final RegistrationCodeRepository registrationCodeRepository;

	public RegistrationCodeDataInitializer(RegistrationCodeRepository registrationCodeRepository) {
		this.registrationCodeRepository = registrationCodeRepository;
	}

	/**
	 * Called on program start.
	 * Initializes the {@link RegistrationCodeRepository} with some sample codes.
	 */
	@Override
	public void initialize() {


		String testCodeForRegistration = "1234567890";
		String dummyUserCode = "0123456789";

		if (!registrationCodeRepository.existsByCode(testCodeForRegistration)) {
			registrationCodeRepository.save(new RegistrationCode(testCodeForRegistration, "aaaaaa"));
		}
		if (!registrationCodeRepository.existsByCode(dummyUserCode)) {
			registrationCodeRepository.save(new RegistrationCode(dummyUserCode, "bbbbbb"));
		}
	}
}
