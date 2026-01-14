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


	Optional<User> findByCardID(String cardID);

	Optional<User> findByUserPin_Pin(String userPin);

	User findByUserAccountId(UserAccount.UserAccountIdentifier id);
}
