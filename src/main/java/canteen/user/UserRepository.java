package canteen.user;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

import org.salespointframework.useraccount.UserAccount;
import java.util.Optional;

/**
 * A repository interface to manage {@link User} instances.
 */
public interface UserRepository extends CrudRepository<User, User.UserIdentifier> {

	/**
	 * Re-declared {@link CrudRepository#findAll()} to return a {@link Streamable} instead of {@link Iterable}.
	 */
	@Override
	Streamable<User> findAll();

	/**
	 * Returns the corresponding {@link User} to the given {@link UserAccount} if one exists in this repository.
	 *
	 * @param userAccount {@link UserAccount} for which the corresponding {@link User} should be found
	 *
	 * @return a {@link Optional} of type {@link User} containing the user if a user has been found for the userAccount
	 */
	Optional<User> findByUserAccount(UserAccount userAccount);


	/**
	 * Finds a user by their card ID.
	 *
	 * @param cardID The card ID to search for
	 * @return {@link Optional} containing the {@link User} if found
	 */
	Optional<User> findByCardID(String cardID);

	Optional<User> findByUserPin_Pin(String userPin);

	/**
	 * Finds a user by their user account identifier.
	 *
	 * @param id The {@link UserAccount.UserAccountIdentifier} to search for
	 * @return The {@link User} associated with the identifier, or null if not found
	 */
	User findByUserAccountId(UserAccount.UserAccountIdentifier id);
}
