package kickstart.orders;

import kickstart.menu.Dish;
import kickstart.menu.MenuEntry;
import kickstart.user.User;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

import java.time.LocalDate;

/**
 * A repository interface to manage {@link MenuOrder} instances.
 */
interface MenuOrderRepository extends CrudRepository<MenuOrder, MenuOrder.MenuOrderIdentifier> {

	/**
	 * Re-declared {@link CrudRepository#findAll()} to return a {@link Streamable} instead of {@link Iterable}.
	 */
	@NotNull
	@Override
	Streamable<MenuOrder> findAll();

	/**
	 * Returns a {@link Streamable} of all {@link MenuOrder} objects in the {@link MenuOrderRepository} from a certain {@link User}.
	 *
	 * @param user {@link User} from which all orders should be returned.
	 *
	 * @return {@link Streamable} of all {@link MenuOrder} objects linked to the given {@link User}
	 */
	Streamable<MenuOrder> findByUser(User user);
}
