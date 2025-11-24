package kickstart.orders;

import kickstart.menu.Dish;
import kickstart.menu.MenuEntry;
import kickstart.user.User;
import org.jetbrains.annotations.NotNull;
import org.salespointframework.order.Order;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

import java.time.LocalDate;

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

	/**
	 * Returns a {@link Streamable} of all {@link MenuOrder} objects in the {@link MenuOrderRepository} for a certain {@link Dish}.
	 *
	 * @param dish {@link Dish} for which all orders should be returned.
	 *
	 * @return {@link Streamable} of all {@link MenuOrder} objects linked to the given {@link Dish}
	 */
	Streamable<MenuOrder> findByDish(Dish dish);

	/**
	 * Returns a {@link Streamable} of all {@link MenuOrder} objects in the {@link MenuOrderRepository} for a certain {@link LocalDate}.
	 *
	 * @param serveDate {@link LocalDate} for which all orders should be returned.
	 *
	 * @return {@link Streamable} of all {@link MenuOrder} objects linked to the given {@link LocalDate}
	 */
	Streamable<MenuOrder> findByServeDate(LocalDate serveDate);

	Streamable<MenuOrder> findByUserAccountIdentifier(UserAccount.UserAccountIdentifier identifier);
}
