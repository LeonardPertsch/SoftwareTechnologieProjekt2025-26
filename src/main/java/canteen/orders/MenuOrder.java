package canteen.orders;

import jakarta.persistence.*;
import canteen.menu.Dish;
import canteen.menu.MenuEntry;
import canteen.user.User;
import org.salespointframework.order.Order;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents an order of a {@link MenuEntry} from a {@link  User}.
 * Stores the {@link MenuEntry}, {@link  User} and time at which the order was created.
 */
@Entity
@org.springframework.core.annotation.Order
public class MenuOrder extends Order {

	@ManyToOne
	@JoinColumn
	private Dish dish;
	@Temporal(TemporalType.DATE)
	@DateTimeFormat(pattern="dd-MM-yyyy")
	private LocalDate serveDate;

	@Column
	private LocalDateTime receivedAt;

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

		if(order == null) {
			throw new NullPointerException("Failed to create menu order. Order must not be null.");
		}

		this.dish = order.getDish();
		this.serveDate = order.getDate();
	}

	public void setOrder(MenuEntry order) {
		this.dish = order.getDish();
	}

	public Dish getDish() {
		return dish;
	}

	/**
	 * @return the serve date of the ordered dish as a {@link LocalDate}.
	 */
	public LocalDate getServeDate() {
		return serveDate;
	}

	public LocalDateTime getReceivedAt() {
		return receivedAt;
	}

	public void markAsReceived() {
		this.receivedAt = LocalDateTime.now();
	}

}
