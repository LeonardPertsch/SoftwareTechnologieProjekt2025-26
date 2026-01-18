package canteen.user.pin;

import canteen.user.User;
import canteen.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * AT0121 COLLECT FOOD WITH PIN (in 3 use limit)
 */
@SpringBootTest
@Transactional
class UserPinRepositoryTest {

	@Autowired
	private UserPinRepository pinRepository;
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private UserAccountManagement userAccountManagement;

	/**
	 * AT0121 COLLECT FOOD WITH PIN (in 3 use limit)
	 */
	@Test
	void shouldPreventDuplicatePins() {
		UserAccount acc1 = userAccountManagement.create(
			"alice@test.de",
			UnencryptedPassword.of("123"),
			Role.of("USER")
		);
		userAccountManagement.save(acc1);

		UserAccount acc2 = userAccountManagement.create(
			"bob@test.de",
			UnencryptedPassword.of("123"),
			Role.of("USER")
		);
		userAccountManagement.save(acc2);

		User user1 = userRepository.save(new User(acc1, "Alice", "CARD_001"));
		User user2 = userRepository.save(new User(acc2, "Bob", "CARD_002"));

		pinRepository.saveAndFlush(new UserPin(user1, "12345"));

		assertThrows(DataIntegrityViolationException.class, () -> {
			pinRepository.saveAndFlush(new UserPin(user2, "12345"));
		});
	}
}