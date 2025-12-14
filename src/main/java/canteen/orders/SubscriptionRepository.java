package canteen.orders;

import canteen.menu.Dish;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

import java.util.Optional;

/**
 * A repository interface to manage {@link Subscription} instances.
 */
public interface SubscriptionRepository extends CrudRepository<Subscription, Long>{

	/**
	 * Re-declared {@link CrudRepository#findAll()} to return a {@link Streamable} instead of {@link Iterable}.
	 */
	@Override
	Streamable<Subscription> findAll();

	/**
	 * Returns a {@link Streamable} of all {@link Subscription} objects in the {@link SubscriptionRepository} for a
	 * certain {@link UserAccount}.
	 *
	 * @param userAccount {@link UserAccount} for which should be checked if a subscription exists.
	 *
	 * @return {@link Optional} of {@link Subscription} object linked to the given {@link UserAccount}
	 */
	Optional<Subscription> findByUserAccount(UserAccount userAccount);
}
