package canteen.orders;

import jakarta.persistence.*;
import org.salespointframework.useraccount.UserAccount;

@Entity
public class Subscription {
	@Id
	@GeneratedValue
	private long id;

	@ManyToOne
	private UserAccount userAccount;

	public Subscription() {}

	/**
	 * Creates a new {@link Subscription}
	 *
	 * @param userAccount {@link UserAccount} that created the request
	 */
	public Subscription(UserAccount userAccount) {
		this.userAccount = userAccount;
	}

	public long getId() {
		return id;
	}

	public UserAccount getUserAccount() {
		return userAccount;
	}
}
