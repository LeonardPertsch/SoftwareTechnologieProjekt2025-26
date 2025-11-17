package kickstart.orders;

import jakarta.transaction.Transactional;
import kickstart.menu.MenuEntry;
import kickstart.user.User;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.util.List;

/**
 * Manages the {@link MenuOrder} objects providing functionality to add, and delete them as well as retrieve them from their repository.
 */
@Service("ordersOrderManagement")
@Transactional
public class OrderManagement {
	private final MenuOrderRepository orderRepository;

	/**
	 * Creates a OrderManagement object with a {@link MenuOrderRepository} as parameter.
	 *
	 * @param orderRepository {@link MenuOrderRepository} persistently storing {@link MenuOrder} objects. Must not be {@literal  null}
	 */
	OrderManagement(MenuOrderRepository orderRepository) {
		this.orderRepository = orderRepository;
	}

	/**
	 * Adds a new {@link MenuOrder} to the {@link MenuOrderRepository}.
	 *
	 * @param order {@link MenuOrder} that should be saved. Must not be {@literal  null}
	 *
	 * @throws IllegalArgumentException if there is already an order by the user for the same {@link MenuEntry} or if there already is an order by the user on the same day.
	 */
	public void addOrder(MenuOrder order) {
		Assert.notNull(orderRepository, "MenuEntryRepository must not be null!");
		Assert.notNull(order, "order must not be null!");

		for (MenuOrder userOrders: orderRepository.findByUser(order.getUser())){
			if(userOrders.getOrder().hasId(order.getOrder().getId())){
				throw new IllegalArgumentException("Order already exists");
			}
			else if(userOrders.getServeDate().isEqual(order.getServeDate())){
				throw new IllegalArgumentException("There is already an order placed for this date.");
			}
		}
		orderRepository.save(order);
	}

	/**
	 * Removes a {@link MenuOrder} from the {@link MenuOrderRepository} if a menu entry with the same {@link MenuOrder.MenuOrderIdentifier} exists in there.
	 *
	 * @param order {@link MenuOrder} that should be removed. Can be {@literal  null} in which case nothing happens.
	 */
	public void removeOrder(MenuOrder order) {
		if(order == null) return;

		for (MenuOrder orders : orderRepository.findByUser(order.getUser())) {
			if (orders.getOrder().hasId(order.getOrder().getId())){
				orderRepository.delete(orders);
				break;
			}
		}
	}

	/**
	 * Returns a {@link Streamable} of all {@link MenuOrder} objects in the {@link MenuOrderRepository} from a certain {@link User}.
	 *
	 * @param user {@link User} from which all orders should be returned.
	 *
	 * @return {@link Streamable} of all {@link MenuOrder} objects linked to the given {@link User}
	 */
	public List<MenuOrder> getUserOrders(User user) {
		return orderRepository.findByUser(user).toList();
	}

	/**
	 * Returns a {@link Streamable} of {@link MenuOrder} containing all menu orders in the {@link MenuOrderRepository} with the given {@link MenuEntry} as the order.
	 *
	 * @param order {@link MenuEntry} menu entries for which all orders should be returned
	 * @return {@link Streamable} of {@link MenuOrder} containing all matching menu orders
	 */
	public Streamable<MenuOrder> findByOrder(MenuEntry order){
		return orderRepository.findByOrder(order);
	}

	/**
	 * Returns true if the given {@link User} has ordered the given {@link MenuEntry}.
	 *
	 * @param user {@link User} for which is checked if he ordered the menu entry
	 * @param menuEntry {@link MenuEntry} that is checked for
	 * @return true, if the user has ordered the entry. false, if the user hasn't ordered the entry.
	 */
	public boolean hasOrdered(User user, MenuEntry menuEntry) {
		var orders = orderRepository.findByUser(user);

		return orders.stream().anyMatch(order -> order.getOrder().equals(menuEntry));
	}
}
