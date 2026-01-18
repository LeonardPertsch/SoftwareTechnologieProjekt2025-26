package canteen.user;

import canteen.user.pin.UserPin;
import jakarta.persistence.*;
import org.jmolecules.ddd.types.Identifier;
import org.salespointframework.core.AbstractAggregateRoot;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.util.Assert;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Represents an authenticated user in the system.
 * Each user gets stored persistently in a {@link UserRepository} with a unique {@link UserIdentifier} as the key.
 */
@Entity
public class User extends AbstractAggregateRoot<User.UserIdentifier> {

	private @EmbeddedId UserIdentifier id = new UserIdentifier();

	@OneToOne
	private UserAccount userAccount;
	private String name;
	private String cardID;
	private LocalDate registrationDate;

	@OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
	private UserPin userPin;

	/**
	 * Creates a user from the given parameters without a card id.
	 *
	 * @param userAccount {@link UserAccount} that stores some of the user's data like password email, etc. Must not be {@literal  null}
	 * @param name {@link String} containing the name of the user. Must not be {@literal  null}
	 */
	public User(UserAccount userAccount, String name) {
		Assert.notNull(userAccount, "UserAccount must not be null!");
		Assert.notNull(name, "name must not be null!");

		this.userAccount = userAccount;
		this.name = name;
		this.registrationDate = LocalDate.now();
	}

	/**
	 * Creates a user from the given parameters.
	 *
	 * @param userAccount {@link UserAccount} that stores some of the user's data like password email, etc. Must not be {@literal  null}
	 * @param name {@link String} on which the dish is served. Must not be {@literal  null}
	 * @param cardID {@link String} containing the 10-digit card id for the user. Must not be {@literal  null}
	 */
	public User(UserAccount userAccount, String name, String cardID) {
		Assert.notNull(userAccount, "UserAccount must not be null!");
		Assert.notNull(name, "name must not be null!");
		Assert.notNull(cardID, "cardID must not be null!");

		this.userAccount = userAccount;
		this.name = name;
		this.cardID = cardID;
		this.registrationDate = LocalDate.now();
	}

	/**
	 * Creates an unnamed user from the given parameters.
	 *
	 * @param userAccount {@link UserAccount} that stores some of the user's data like password email, etc. Must not be {@literal  null}
	 */
	public User(UserAccount userAccount) {
		Assert.notNull(userAccount, "UserAccount must not be null");

		this.userAccount = userAccount;
		this.name = "Unnamed";
		this.id = new UserIdentifier(UUID.randomUUID());
		this.registrationDate = LocalDate.now();
	}


	/**
	 * Default constructor for JPA. Should not be used directly.
	 */
	public User(){
		// Leerer Konstruktor für JPA
	}

	public void assignPin(UserPin userPin) {
		Assert.notNull(userPin, "UserPin must not be null");
		this.userPin = userPin;
		userPin.setUser(this);
	}

	public Optional<UserPin> getUserPin() {
		return Optional.ofNullable(userPin);
	}


	/**
	 * Returns the user's name.
	 *
	 * @return The name string
	 */
	public String getName() {
		return name;
	}

	/**
	 * Sets the user's name.
	 *
	 * @param name The name to set
	 */
	public void setName(String name) {
		this.name = name;
	}


	/**
	 * Returns the unique identifier of this user.
	 *
	 * @return The {@link UserIdentifier}
	 */
	public UserIdentifier getId() {
		return id;
	}

	/**
	 * Returns the user account associated with this user.
	 *
	 * @return The {@link UserAccount}
	 */
	public UserAccount getUserAccount() {
		return userAccount;
	}


	/**
	 * Sets the user account for this user.
	 *
	 * @param userAccount The {@link UserAccount} to set
	 */
	public void setUserAccount(UserAccount userAccount) {
		this.userAccount = userAccount;
	}



	/**
	 * Returns the card ID of this user.
	 *
	 * @return The card ID string
	 */
	public String getCardID() {
		return cardID;
	}


	/**
	 * Sets the card ID for this user.
	 *
	 * @param cardID The card ID to set. Must not be {@literal null}
	 */
	public void setCardID(String cardID) {
		Assert.notNull(cardID, "cardID must not be null!");
		this.cardID = cardID;
	}

	/**
	 * Returns the registration date of this user.
	 *
	 * @return The registration date as {@link LocalDate}
	 */
	public LocalDate getRegistrationDate() {
		return registrationDate;
	}

	/**
	 * Sets the registration date for this user.
	 *
	 * @param registrationDate The registration date to set
	 */
	public void setRegistrationDate(LocalDate registrationDate) {
		this.registrationDate = registrationDate;
	}

	/**
	 * A unique identifier used as key for {@link User} objects in a {@link UserRepository}
	 */
	@Embeddable
	public static final class UserIdentifier implements Identifier, Serializable {
		private final UUID identifier;

		/**
		 * Initializes the identifier with a randomly generated {@link UUID}
		 */
		public UserIdentifier() {
			this.identifier = UUID.randomUUID();
		}

		/**
		 * Initializes the identifier with a given {@link UUID}
		 */
		public UserIdentifier(UUID identifier) {
			this.identifier = identifier;
		}

		@Override
		public String toString() {
			return identifier.toString();
		}

		@Override
		public int hashCode() {
			return Objects.hash(identifier);
		}

		@Override
		public boolean equals(Object obj) {
			if (obj == this) {
				return true;
			}

			if (!(obj instanceof UserIdentifier that)) {
				return false;
			}

			return this.identifier.equals(that.identifier);
		}
	}
}