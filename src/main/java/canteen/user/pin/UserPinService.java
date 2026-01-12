package canteen.user.pin;

import canteen.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserPinService {

	private final UserPinRepository userPinRepository;
	private final PinGenerator pinGenerator;

	public UserPinService(UserPinRepository userPinRepository,
						  PinGenerator pinGenerator) {
		this.userPinRepository = userPinRepository;
		this.pinGenerator = pinGenerator;
	}

	@Transactional
	public void rotatePinIfNeeded(UserPin userPin) {
		if (!userPin.isValidForCurrentMonth()) {
			userPin.rotate(pinGenerator.generate());
			userPinRepository.save(userPin);
		}
	}

	@Transactional
	public void usePin(UserPin userPin, String enteredPin) {
		rotatePinIfNeeded(userPin);
		userPin.use(enteredPin);
	}

	@Transactional
	public UserPin createForUser(User user) {
		String pin = pinGenerator.generate();
		UserPin userPin = new UserPin(user, pin);
		return userPinRepository.save(userPin);
	}
}
