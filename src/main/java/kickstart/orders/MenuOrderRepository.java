package kickstart.orders;

import kickstart.menu.MenuEntry;
import kickstart.user.User;
import org.jetbrains.annotations.NotNull;
import org.salespointframework.order.Order;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

/**
 * A repository interface to manage {@link MenuOrder} instances.
 */
public interface MenuOrderRepository extends CrudRepository<MenuOrder, Order.OrderIdentifier> {

	/**
	 * Re-declared {@link CrudRepository#findAll()} to return a {@link Streamable} instead of {@link Iterable}.
	 */
	@NotNull
	@Override
	Streamable<MenuOrder> findAll();

//	/**
//	 * Returns a {@link Streamable} of all {@link MenuOrder} objects in the {@link MenuOrderRepository} from a certain {@link UserAccount}.
//	 *
//	 * @param user {@link UserAccount} from which all orders should be returned.
//	 *
//	 * @return {@link Streamable} of all {@link MenuOrder} objects linked to the given {@link UserAccount}
//	 */
//	Streamable<MenuOrder> findByUser(UserAccount user);

	/**
	 * Returns a {@link Streamable} of all {@link MenuOrder} objects in the {@link MenuOrderRepository} for a certain {@link MenuEntry}.
	 *
	 * @param order {@link MenuEntry} for which all orders should be returned.
	 *
	 * @return {@link Streamable} of all {@link MenuOrder} objects linked to the given {@link MenuEntry}
	 */
	Streamable<MenuOrder> findByOrder(MenuEntry order);
}
