package canteen.user.pin;

import canteen.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository interface for UserPin entities.
 * Provides methods to find UserPins by user or PIN string.
 */
public interface UserPinRepository extends JpaRepository<UserPin, Long> {

	/**
	 * Finds a UserPin by the associated user.
	 *
	 * @param user the user to search for
	 * @return an Optional containing the UserPin if found, empty otherwise
	 */
	Optional<UserPin> findByUser(User user);

	/**
	 * Finds a UserPin by the PIN string.
	 *
	 * @param pin the PIN string to search for
	 * @return an Optional containing the UserPin if found, empty otherwise
	 */
	Optional<UserPin> findByPin(String pin);
}
