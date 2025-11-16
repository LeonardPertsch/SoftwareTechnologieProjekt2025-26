package kickstart.menu;

import jakarta.transaction.Transactional;
import kickstart.user.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class OrderManagement {
	private final MenuOrderRepository orderRepository;

	OrderManagement(MenuOrderRepository orderRepository) {
		this.orderRepository = orderRepository;
	}

	public void addOrder(MenuOrder order) {
		for (MenuOrder userOrders: orderRepository.findByUser(order.getUser())){
			if(userOrders.getOrder().hasId(order.getOrder().getId())){
				throw new IllegalArgumentException("Order already exists");
			}
			else if(userOrders.getDate().isEqual(order.getDate())){
				throw new IllegalArgumentException("There is already an order placed for this date.");
			}
		}
		orderRepository.save(order);
	}

	public void removeOrder(MenuOrder order) {
		for (MenuOrder orders : orderRepository.findByUser(order.getUser())) {
			if (orders.getOrder().hasId(order.getOrder().getId())){
				orderRepository.delete(orders);
				break;
			}
		}
	}

	public List<MenuOrder> getUserOrders(User user) {
		return orderRepository.findByUser(user).toList();
	}

	public boolean hasOrdered(User user, MenuEntry menuEntry) {
		var orders = orderRepository.findByUser(user);

		return orders.stream().anyMatch(order -> order.getOrder().equals(menuEntry));
	}
}
