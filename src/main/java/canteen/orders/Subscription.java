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

	/**
	 * Default constructor for JPA.
	 */
	public Subscription() {}

	/**
	 * Creates a new {@link Subscription}
	 *
	 * @param userAccount {@link UserAccount} that created the request
	 */
	public Subscription(UserAccount userAccount) {
		this.userAccount = userAccount;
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
}
