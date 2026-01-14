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
	 * Default constructor for JPA.
	 * Deprecated in SalesPoint - use constructor with UserAccount instead.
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

	/**
	 * Sets the menu entry for this order.
	 *
	 * @param order the menu entry containing the dish to be ordered
	 */
	public void setOrder(MenuEntry order) {
		this.dish = order.getDish();
	}


	/**
	 * Returns the dish that was ordered.
	 *
	 * @return the ordered dish
	 */
	public Dish getDish() {
		return dish;
	}

	/**
	 * @return the serve date of the ordered dish as a {@link LocalDate}.
	 */
	public LocalDate getServeDate() {
		return serveDate;
	}


	/**
	 * Returns the timestamp when the order was received/picked up.
	 *
	 * @return the received timestamp, or null if not yet received
	 */
	public LocalDateTime getReceivedAt() {
		return receivedAt;
	}

	/**
	 * Marks this order as received by setting the current timestamp.
	 */
	public void markAsReceived() {
		this.receivedAt = LocalDateTime.now();
	}

}
