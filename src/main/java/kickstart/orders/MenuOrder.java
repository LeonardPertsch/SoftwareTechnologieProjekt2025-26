package kickstart.orders;

import jakarta.persistence.*;
import kickstart.menu.Dish;
import kickstart.menu.MenuEntry;
import kickstart.user.User;
import org.salespointframework.order.Order;
import org.salespointframework.useraccount.UserAccount;
import java.time.LocalDate;

/**
 * Represents an order of a {@link MenuEntry} from a {@link  User}.
 * Stores the {@link MenuEntry}, {@link  User} and time at which the order was created.
 */
@Entity
@org.springframework.core.annotation.Order
public class MenuOrder extends Order {

	//TODO: add order state as shown in analysis class diagram

	@ManyToOne
	@JoinColumn
	private MenuEntry order;

	/**
	 * The constructor without args is deprecated in salespoint.
	 * Instead, a user account must be given as argument.
	 */
	@Deprecated
	public MenuOrder() {}

	/**
	 * Creates a menu MenuOrder from the given parameters.
	 *
	 * @param order {@link MenuEntry} containing the {@link Dish} that is ordered. Must not be {@literal  null}
	 */

	public MenuOrder(UserAccount account, MenuEntry order) {
		super(account.getId());

		if(order == null) throw new NullPointerException("Failed to create menu order. Order must not be null.");

		this.order = order;
	}

	public void setOrder(MenuEntry order) {
		this.order = order;
	}

	public MenuEntry getOrder() {
		return order;
	}

	/**
	 * @return the serve date of the ordered dish as a {@link LocalDate}.
	 */
	public LocalDate getServeDate() {
		return order.getDate();
	}


}
