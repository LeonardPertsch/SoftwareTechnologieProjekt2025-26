package canteen.user.pin;

import canteen.user.User;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.concurrent.ThreadLocalRandom;

@Service
public class UserPinService {

	private static final int PIN_LENGTH = 5;
	private final UserPinRepository userPinRepository;

	public UserPinService(UserPinRepository userPinRepository) {
		this.userPinRepository = userPinRepository;
	}

	public UserPin createForUser(User user) {
		for (int i = 0; i < 10; i++) {
			try {
				return userPinRepository.save(new UserPin(user, generatePin()));
			} catch (DataIntegrityViolationException ignored) {}
		}
		throw new IllegalStateException("Could not generate unique PIN");
	}

	private String generatePin() {
		int max = (int) Math.pow(10, PIN_LENGTH);
		int number = ThreadLocalRandom.current().nextInt(max);

		return String.format("%0" + PIN_LENGTH + "d", number);
	}
}
