package kickstart.user;

import jakarta.persistence.*;
import org.jmolecules.ddd.types.Identifier;
import org.salespointframework.core.AbstractAggregateRoot;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.util.Assert;

import java.io.Serializable;
import java.util.UUID;

@Entity
public class User extends AbstractAggregateRoot<kickstart.user.User.UserIdentifier> {

	private @EmbeddedId kickstart.user.User.UserIdentifier id = new kickstart.user.User.UserIdentifier();

	@OneToOne
	private UserAccount userAccount;
	private String name;
	private String cardID;

	public User(){}

	//Damit die Tests nicht failen
	public User(UserAccount userAccount, String name) {
		Assert.notNull(userAccount, "UserAccount must not be null!");
		this.userAccount = userAccount;
		this.name = name;
	}

	public User(UserAccount userAccount, String name, String cardID) {
		Assert.notNull(userAccount, "UserAccount must not be null!");
		this.userAccount = userAccount;
		this.name = name;
		this.cardID = cardID;
	}

	public User(UserAccount userAccount) {
		Assert.notNull(userAccount, "UserAccount must not be null");

		this.userAccount = userAccount;
		this.name = "Unnamed";
		this.id = new kickstart.user.User.UserIdentifier(UUID.randomUUID());
	}



	public kickstart.user.User.UserIdentifier getId() {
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

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
}

