package kickstart.user.admin.RegistrationLetter;
import org.springframework.stereotype.Service;

import java.util.Random;

/**
 * Used for generating {@link RegistrationCode} objects.
 */
@Service
public class RegistrationCodeService {
	private RegistrationCodeRepository registrationCodeRepository;
	private Random random = new Random();
	StringBuilder stringbuilder = new StringBuilder();

	/**
	 * Creates a new RegistrationCodeService.
	 *
	 * @param registrationCodeRepository {@link RegistrationCodeRepository} in which the codes should be stored
	 */
	public RegistrationCodeService(RegistrationCodeRepository registrationCodeRepository) {
		this.registrationCodeRepository = registrationCodeRepository;
	}

	/**
	 * Generates a new unique {@link RegistrationCode} and saves it in the {@link RegistrationCodeRepository}.
	 *
	 * @return generated {@link RegistrationCode} object
	 */
	public RegistrationCode generateRegistrationCode() {
		// has to be a string because integers don't allow leading zeroes (001234 gets converted to 1234 when using integers)
		String code;

		//loop until unique code has been found
		do{
			stringbuilder.setLength(0);
			for (int i = 0; i < 10; i++) {
				int digit = random.nextInt(10);
				// 0–9 equally distributed
				stringbuilder.append(digit);
			}

			code = stringbuilder.toString();
		} while (registrationCodeRepository.existsByCode(code));

		RegistrationCode registrationCode = new RegistrationCode(code);
		return registrationCodeRepository.save(registrationCode);
	}
}
