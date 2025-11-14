package kickstart.menu;

import kickstart.user.User;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

interface MenuOrderRepository extends CrudRepository<MenuOrder, MenuOrder.MenuOrderIdentifier> {
	@NotNull
	@Override
	Streamable<MenuOrder> findAll();

	Streamable<MenuOrder> findByUser(User user);
}
