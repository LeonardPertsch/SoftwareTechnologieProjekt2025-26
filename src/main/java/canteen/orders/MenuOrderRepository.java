package canteen.orders;

import canteen.menu.Dish;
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

	/**
	 * Returns a {@link Streamable} of all {@link MenuOrder} objects for a certain {@link UserAccount.UserAccountIdentifier}.
	 *
	 * @param identifier the user account identifier to filter by
	 * @return a streamable of all orders for the given user
	 */
	Streamable<MenuOrder> findByUserAccountIdentifier(UserAccount.UserAccountIdentifier identifier);

	/**
	 * Returns a {@link Streamable} of all {@link MenuOrder} objects with serve dates in a given range.
	 *
	 * @param start the start date of the range (inclusive)
	 * @param end the end date of the range (inclusive)
	 * @return a streamable of all orders within the date range
	 */
	Streamable<MenuOrder> findByServeDateBetween(LocalDate start, LocalDate end);
}