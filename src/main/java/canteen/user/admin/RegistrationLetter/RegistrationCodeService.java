package canteen.user.admin.RegistrationLetter;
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
		String code;

		// Generate unique code
		do {
			stringbuilder.setLength(0);
			for (int i = 0; i < 10; i++) {
				int digit = random.nextInt(10);
				stringbuilder.append(digit);
			}
			code = stringbuilder.toString();
		} while (registrationCodeRepository.existsByCode(code));


		String password = generateRandomPassword(6);

		RegistrationCode registrationCode = new RegistrationCode(code, password);
		return registrationCodeRepository.save(registrationCode);
	}

	/**
	 * Generates a random password consisting of uppercase and lowercase letters.
	 *
	 * @param length The desired length of the password
	 * @return A randomly generated password string
	 */
	private String generateRandomPassword(int length) {
		String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
		StringBuilder password = new StringBuilder();

		for (int i = 0; i < length; i++) {
			password.append(chars.charAt(random.nextInt(chars.length())));
		}

		return password.toString();
	}
}
