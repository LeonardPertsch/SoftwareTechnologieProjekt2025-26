package kickstart.menu;

import kickstart.user.User;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

import java.time.LocalDate;

interface MenuOrderRepository extends CrudRepository<MenuOrder, MenuOrder.MenuOrderIdentifier> {
	@Override
	Streamable<MenuOrder> findAll();

	Streamable<MenuOrder> findByUser(User user);
}
