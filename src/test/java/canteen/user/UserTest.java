package canteen.user;

import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.UserAccount;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

/**
 * AT0020 REGISTER SUCCESSFUL
 */
public class UserTest {

	/**
	 * AT0020 REGISTER SUCCESSFUL
	 */
	@Test
	void createsUserWithValidAccount() {
		// GIVEN
		UserAccount ua = mock(UserAccount.class);

		// WHEN
		User user = new User(ua);

		// THEN
		assertThat(user.getUserAccount()).isSameAs(ua);
		assertThat(user.getId()).isNotNull();
	}
	/**
	 * AT0020 REGISTER SUCCESSFUL
	 */
	@Test
	void identifierIsStable() {
		// GIVEN
		UserAccount ua = mock(UserAccount.class);
		User user = new User(ua);

		// WHEN
		var firstId = user.getId();
		var secondId = user.getId();

		// THEN
		assertThat(firstId).isSameAs(secondId);
	}
	/**
	 * AT0020 REGISTER SUCCESSFUL
	 */
	@Test
	void throwsWhenNoUserAccount() {
		// GIVEN
		UserAccount ua = null;

		// WHEN + THEN
		assertThatThrownBy(() -> new User(ua)).isInstanceOf(IllegalArgumentException.class);
	}
	/**
	 * AT0020 REGISTER SUCCESSFUL
	 */
	@Test
	void twoUsersHaveDifferentIdentifiers() {
		// GIVEN
		UserAccount ua1 = mock(UserAccount.class);
		UserAccount ua2 = mock(UserAccount.class);
		User user1 = new User(ua1);
		User user2 = new User(ua2);

		// WHEN
		var firstId = user1.getId();
		var secondId = user2.getId();

		// THEN
		assertThat(firstId).isNotEqualTo(secondId);
	}
}