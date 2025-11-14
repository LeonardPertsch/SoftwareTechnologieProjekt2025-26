package kickstart.menu;

import jakarta.persistence.*;
import kickstart.user.User;
import org.jmolecules.ddd.types.Identifier;
import org.salespointframework.core.AbstractAggregateRoot;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Entity
public class MenuOrder{

	private @EmbeddedId MenuOrderIdentifier id = new MenuOrderIdentifier();

	@ManyToOne
	@JoinColumn
	private MenuEntry order;

	@ManyToOne
	@JoinColumn
	private User user;

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public MenuEntry getOrder() {
		return order;
	}

	public LocalDate getDate() {
		return order.getDate();
	}

	public void setOrder(MenuEntry order) {
		this.order = order;
	}

	public MenuOrder(MenuEntry order, User user) {
		this.order = order;
		this.user = user;
	}

	public MenuOrder() {}

	public MenuOrderIdentifier getId() {
		return id;
	}

	public LocalDate getOrderDate() {
		return order.getDate();
	}

	@Embeddable
	public static final class MenuOrderIdentifier implements Identifier, Serializable {
		private final UUID identifier;

		public MenuOrderIdentifier() {
			this.identifier = UUID.randomUUID();
		}

		public MenuOrderIdentifier(UUID identifier) {
			this.identifier = identifier;
		}

		@Override
		public String toString() {
			return identifier.toString();
		}

		@Override
		public int hashCode() {

			final int prime = 31;
			int result = 1;

			result = prime * result + (identifier == null ? 0 : identifier.hashCode());

			return result;
		}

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
