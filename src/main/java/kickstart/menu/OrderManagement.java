package kickstart.menu;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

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
				throw new RuntimeException("Order already exists");
			}
		}
		orderRepository.save(order);
	}

	public void removeOrder(MenuOrder order) {
		for (MenuOrder orders : orderRepository.findByUser(order.getUser())) {
			if (orders.getOrder().hasId(order.getOrder().getId())){
				orderRepository.delete(order);
				break;
			}
		}
	}
}
