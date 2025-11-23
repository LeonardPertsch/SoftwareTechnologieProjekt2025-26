package kickstart.orders;

import jakarta.persistence.*;
import kickstart.menu.Dish;
import kickstart.menu.MenuEntry;
import org.jmolecules.ddd.types.Identifier;
import org.salespointframework.core.AbstractAggregateRoot;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Represents an order of a {@link MenuEntry} from a {@link  UserAccount}.
 * Stores the {@link MenuEntry}, {@link  UserAccount} and time at which the order was created.
 */
@Entity
public class MenuOrder extends AbstractAggregateRoot<MenuOrder.MenuOrderIdentifier> {

	private @EmbeddedId MenuOrderIdentifier id = new MenuOrderIdentifier();

	//TODO: add order state as shown in analysis class diagram

	@ManyToOne
	@JoinColumn
	private MenuEntry order;
	@Temporal(TemporalType.DATE)
	@DateTimeFormat(pattern="dd-MM-yyyy")
	LocalDate date;

	@ManyToOne
	@JoinColumn
	private UserAccount user;

	/**
	 * Creates a menu MenuOrder from the given parameters.
	 *
	 * @param order {@link MenuEntry} containing the {@link Dish} that is ordered. Must not be {@literal  null}
	 * @param user {@link UserAccount} user that ordered the dish. Must not be {@literal  null}
	 */
	public MenuOrder(MenuEntry order, UserAccount user) {
		if(order == null) throw new NullPointerException("Failed to create menu order. order must not be null.");
		if(user == null) throw new NullPointerException("Failed to create menu order. user must not be null.");

		this.order = order;
		this.user = user;
		this.date = LocalDate.now();
	}

	public MenuOrder() {}

	public UserAccount getUser() {
		return user;
	}

	public void setUser(UserAccount user) {
		this.user = user;
	}

	public MenuEntry getOrder() {
		return order;
	}

	public void setOrder(MenuEntry order) {
		this.order = order;
	}

	/**
	 * @return the serve date of the ordered dish as a {@link LocalDate}.
	 */
	public LocalDate getServeDate() {
		return order.getDate();
	}

	/**
	 * @return the date where the order has been created {@link LocalDate}.
	 */
	public LocalDate getDate() {return date;}

	public MenuOrderIdentifier getId() {
		return id;
	}

	/**
	 * A unique identifier used as key for {@link MenuOrder} objects in a {@link MenuOrderRepository}
	 */
	@Embeddable
	public static final class MenuOrderIdentifier implements Identifier, Serializable {
		private final UUID identifier;

		/**
		 * Initializes the identifier with a randomly generated {@link UUID}
		 */
		public MenuOrderIdentifier() {
			this.identifier = UUID.randomUUID();
		}

		/**
		 * Initializes the identifier with a given {@link UUID}
		 */
		public MenuOrderIdentifier(UUID identifier) {
			this.identifier = identifier;
		}

		/*
		 * (non-Javadoc)
		 * @see java.lang.Object#toString(java.lang.Object)
		 */
		@Override
		public String toString() {
			return identifier.toString();
		}

		/*
		 * (non-Javadoc)
		 * @see java.lang.Object#hashCode(java.lang.Object)
		 */
		@Override
		public int hashCode() {

			final int prime = 31;
			int result = 1;

			result = prime * result + (identifier == null ? 0 : identifier.hashCode());

			return result;
		}

		/*
		 * (non-Javadoc)
		 * @see java.lang.Object#equals(java.lang.Object)
		 */
		@Override
		public boolean equals(Object obj) {

			if (obj == this) {
				return true;
			}

			if (!(obj instanceof MenuOrderIdentifier that)) {
				return false;
			}

			return this.identifier.equals(that.identifier);
		}
	}
}
