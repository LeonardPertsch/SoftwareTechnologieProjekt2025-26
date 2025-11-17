package kickstart.user.admin.RegistrationLetter;

import org.salespointframework.core.DataInitializer;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;


@Component
@Order(5)
public class RegistrationCodeDataInitializer implements DataInitializer {
	private final RegistrationCodeRepository registrationCodeRepository;

	public RegistrationCodeDataInitializer(RegistrationCodeRepository registrationCodeRepository) {
		this.registrationCodeRepository = registrationCodeRepository;
	}

	@Override
	public void initialize() {


		String testCodeForRegistration = "1234567890";
		String dummyUserCode = "0123456789";

		if (!registrationCodeRepository.existsByCode(testCodeForRegistration)) {
			registrationCodeRepository.save(new RegistrationCode(testCodeForRegistration));
		}
		if (!registrationCodeRepository.existsByCode(dummyUserCode)) {
			registrationCodeRepository.save(new RegistrationCode(dummyUserCode));
		}
	}
}
