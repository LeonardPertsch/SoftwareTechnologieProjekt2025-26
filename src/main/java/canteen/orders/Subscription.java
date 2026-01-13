package canteen.orders;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.salespointframework.useraccount.UserAccount;

/**
 * Represents an active order subscription for a specific user
 */
@Entity
public class Subscription {
	@Id
	@GeneratedValue
	private long id;

	@ManyToOne
	private UserAccount userAccount;
	private boolean vegetarian;
	private boolean active;

	public Subscription() {}
	/**

	 * Creates a new {@link Subscription}
	 *
	 * @param userAccount {@link UserAccount} that created the request
	 * @param vegetarian decides if the subscription should only order vegetarian dishes or not
	 */
	public Subscription(UserAccount userAccount, boolean vegetarian, boolean active) {
		this.userAccount = userAccount;
		this.vegetarian = vegetarian;
		this.active = active;
	}

	public long getId() {
		return id;
	}

	public UserAccount getUserAccount() {
		return userAccount;
	}

	public boolean isVegetarian() {
		return vegetarian;
	}

	public void setVegetarian(boolean vegetarian) {
		this.vegetarian = vegetarian;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}
}
