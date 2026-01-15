package canteen.orders;

import jakarta.persistence.*;
import org.salespointframework.useraccount.UserAccount;

/**
 * Represents a subscription for automatic menu ordering.
 * When active, automatically orders the first available dish each day.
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

	/**
	 * Default constructor for JPA.
	 */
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

	/**
	 * Returns the unique identifier of this subscription.
	 *
	 * @return the subscription ID
	 */
	public long getId() {
		return id;
	}

	/**
	 * Returns the user account associated with this subscription.
	 *
	 * @return the subscribed user account
	 */
	public UserAccount getUserAccount() {
		return userAccount;
	}

	/**
	 * Returns if the subscription only orders vegetarian dishes or not.
	 *
	 * @return if the subscription only orders vegetarian dishes or not
	 */
	public boolean isVegetarian() {
		return vegetarian;
	}

	/**
	 * Sets if the subscription only orders vegetarian dishes or not.
	 *
	 * @param vegetarian determines if the subscription only orders vegetarian dishes or not
	 */
	public void setVegetarian(boolean vegetarian) {
		this.vegetarian = vegetarian;
	}

	/**
	 * Returns if the subscription is active or not.
	 *
	 * @return if the subscription is active or not
	 */
	public boolean isActive() {
		return active;
	}

	/**
	 * Returns if the subscription is active or not.
	 *
	 *@param active determines if the subscription is active or not
	 */
	public void setActive(boolean active) {
		this.active = active;
	}
}
