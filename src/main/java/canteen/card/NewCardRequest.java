package canteen.card;

import org.salespointframework.useraccount.UserAccount;
import org.jmolecules.ddd.types.AggregateRoot;
import org.jmolecules.ddd.types.Identifier;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.Objects;

/**
 * represents a request from a user to get a new RFID card with a new card id
 */
@Entity
public class NewCardRequest implements AggregateRoot<NewCardRequest, NewCardRequest.NewCardRequestId> {

	@EmbeddedId
	private NewCardRequestId id;

	@OneToOne
	@NotNull
	private UserAccount requestingUser;

	@Enumerated(EnumType.STRING)
	@NotNull
	private CardRequestStatus status;

	@NotNull
	@Column(unique = true)
	private String newCodeIdentifier;

	private LocalDateTime requestedAt;

	protected NewCardRequest() {}

	/**
	 * Constructs a new card request with pending status.
	 *
	 * @param requestingUser the user account requesting a new card
	 * @param newCodeIdentifier the new card identifier to be assigned
	 */
	public NewCardRequest(UserAccount requestingUser, String newCodeIdentifier) {
		this.id = NewCardRequestId.of(UUID.randomUUID());
		this.requestingUser = requestingUser;
		this.newCodeIdentifier = newCodeIdentifier;
		this.status = CardRequestStatus.PENDING;
		this.requestedAt = LocalDateTime.now();
	}
	/**
	 * Returns the timestamp when the request was created.
	 *
	 * @return the request creation timestamp
	 */
	public LocalDateTime getRequestedAt() {
		return requestedAt;
	}

	/**
	 * Returns a numeric representation of the request ID.
	 *
	 * @return a numeric ID derived from the UUID
	 */
	public Long getNumericId() {
		return this.id.toUUID().getMostSignificantBits() & Long.MAX_VALUE;
	}


	/**
	 * Returns the unique identifier of this request.
	 *
	 * @return the request ID
	 */
	@Override
	public NewCardRequestId getId() { return id; }

	/**
	 * Returns the user account that requested the new card.
	 *
	 * @return the requesting user account
	 */
	public UserAccount getRequestingUser() {
		return requestingUser;
	}

	/**
	 * Returns the current status of the card request.
	 *
	 * @return the request status
	 */
	public CardRequestStatus getStatus() {
		return status;
	}

	/**
	 * Sets the status of the card request.
	 *
	 * @param status the new status
	 */
	public void setStatus(CardRequestStatus status) {
		this.status = status;
	}

	/**
	 * Returns the new card identifier for this request.
	 *
	 * @return the new card code identifier
	 */
	public String getNewCodeIdentifier() {
		return newCodeIdentifier;
	}

	/**
	 * Identifier for a {@link NewCardRequest}.
	 * Uses a UUID as the underlying identifier.
	 */
	public static class NewCardRequestId implements Identifier, Serializable {

		private static final long serialVersionUID = 1L;

		private final UUID id;

		protected NewCardRequestId() {
			this.id = null;
		}

		private NewCardRequestId(UUID id) {
			this.id = id;
		}

		/**
		 * Creates a new request ID from the given UUID.
		 *
		 * @param id the UUID to use as identifier
		 * @return a new NewCardRequestId instance
		 */
		public static NewCardRequestId of(UUID id) {
			return new NewCardRequestId(id);
		}


		/**
		 * Converts this identifier to a UUID.
		 *
		 * @return the underlying UUID
		 */
		public UUID toUUID() { return id; }

		@Override
		public boolean equals(Object o) {
			if (this == o) {
				return true;
			}
			if (o == null || getClass() != o.getClass()){
				return false;
			}
			NewCardRequestId that = (NewCardRequestId) o;
			return Objects.equals(id, that.id);
		}

		@Override
		public int hashCode() {
			return Objects.hash(id);
		}
	}
}