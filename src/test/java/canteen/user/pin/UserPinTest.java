package canteen.user.pin;

import canteen.user.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.UserAccount;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

/**
 * AT0121 COLLECT FOOD WITH PIN (in 3 use limit)
 * AT0122 PIN LIMIT EXCEEDED
 * AT0131 LATE ORDER WITH PIN
 * AT0132 LATE ORDER WITH PIN (invalid cause pin limit)
 */
class UserPinTest {

	/**
	 * AT0121 COLLECT FOOD WITH PIN (in 3 use limit) and AT0122 PIN LIMIT EXCEEDED
	 */
	@Test
	@DisplayName("Unit: PIN Nutzungslimit von 3 muss eingehalten werden")
	void pinUsageLimits() {
		User user = new User(mock(UserAccount.class), "TestUser");
		UserPin pin = new UserPin(user, "12345");

		assertThat(pin.getRemainingUses()).isEqualTo(3);

		pin.use();
		pin.use();
		pin.use();

		assertThat(pin.getRemainingUses()).isEqualTo(0);
		assertThrows(IllegalStateException.class, pin::use);
	}

	/**
	 * kein AT
	 */
	@Test
	@DisplayName("Unit: Null-Checks im Konstruktor")
	void constructorNullChecks() {
		assertThrows(IllegalArgumentException.class, () -> new UserPin(null, "12345"));
		assertThrows(IllegalArgumentException.class, () -> new UserPin(mock(User.class), null));
	}
}