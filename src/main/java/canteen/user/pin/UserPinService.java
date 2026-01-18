package canteen.user.pin;

import canteen.user.User;
import org.salespointframework.time.BusinessTime;
import org.springframework.context.event.EventListener;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Service for managing user PINs.
 * Handles the creation of unique PINs for users.
 */
@Service
public class UserPinService {

	private static final int PIN_LENGTH = 5;
	private final UserPinRepository userPinRepository;

	/**
	 * Constructs a new UserPinService with the specified repository.
	 *
	 * @param userPinRepository the repository for UserPin entities
	 */
	public UserPinService(UserPinRepository userPinRepository) {
		this.userPinRepository = userPinRepository;
	}


	/**
	 * Creates a new PIN for the specified user.
	 * Attempts up to 10 times to generate a unique PIN.
	 *
	 * @param user the user for whom to create a PIN
	 * @return the created UserPin entity
	 * @throws IllegalStateException if a unique PIN could not be generated after 10 attempts
	 */
	public UserPin createForUser(User user) {
		for (int i = 0; i < 10; i++) {
			try {
				return userPinRepository.save(new UserPin(user, generatePin()));
			} catch (DataIntegrityViolationException ignored) {
				//fill
			}
		}
		throw new IllegalStateException("Could not generate unique PIN");
	}


	/**
	 * Generates a random PIN string of the specified length.
	 *
	 * @return a randomly generated PIN string with leading zeros if necessary
	 */
	private String generatePin() {
		int max = (int) Math.pow(10, PIN_LENGTH);
		int number = ThreadLocalRandom.current().nextInt(max);

		return String.format("%0" + PIN_LENGTH + "d", number);
	}
}
