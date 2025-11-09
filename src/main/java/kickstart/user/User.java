package kickstart.user;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import org.jmolecules.ddd.types.Identifier;
import org.salespointframework.core.AbstractAggregateRoot;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.util.Assert;

import java.io.Serializable;
import java.util.UUID;

@Entity
public class User extends AbstractAggregateRoot<User.UserIdentifier> {

	private @EmbeddedId UserIdentifier id = new UserIdentifier();

	@OneToOne
	private UserAccount userAccount;
	public User() {}

	public User(UserAccount userAccount) {
		Assert.notNull(userAccount, "UserAccount must not be null!");
		this.userAccount = userAccount;
	}

	public UserIdentifier getId() {
		return id;
	}

	public UserAccount getUserAccount() {
		return userAccount;
	}

	@Embeddable
	public static final class UserIdentifier implements Identifier, Serializable {
		private final UUID identifier;

		UserIdentifier() {
			this.identifier = UUID.randomUUID();
		}

		UserIdentifier(UUID identifier) {
			this.identifier = identifier;
		}
	}
}
