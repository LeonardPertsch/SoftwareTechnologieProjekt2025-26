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

	public NewCardRequest(UserAccount requestingUser, String newCodeIdentifier) {
		this.id = NewCardRequestId.of(UUID.randomUUID());
		this.requestingUser = requestingUser;
		this.newCodeIdentifier = newCodeIdentifier;
		this.status = CardRequestStatus.PENDING;
		this.requestedAt = LocalDateTime.now();
	}

	public LocalDateTime getRequestedAt() {
		return requestedAt;
	}
	public Long getNumericId() {
		return this.id.toUUID().getMostSignificantBits() & Long.MAX_VALUE;
	}

	@Override
	public NewCardRequestId getId() { return id; }

	// --- getters and setters ---

	public UserAccount getRequestingUser() {
		return requestingUser;
	}

	public CardRequestStatus getStatus() {
		return status;
	}

	public void setStatus(CardRequestStatus status) {
		this.status = status;
	}

	public String getNewCodeIdentifier() {
		return newCodeIdentifier;
	}
	// -------------------------------------------------------------------

	public static class NewCardRequestId implements Identifier, Serializable {

		private static final long serialVersionUID = 1L;

		private final UUID id;

		protected NewCardRequestId() {
			this.id = null;
		}

		private NewCardRequestId(UUID id) {
			this.id = id;
		}

		public static NewCardRequestId of(UUID id) {
			return new NewCardRequestId(id);
		}

		public UUID toUUID() { return id; }

		@Override
		public boolean equals(Object o) {
			if (this == o) return true;
			if (o == null || getClass() != o.getClass()) return false;
			NewCardRequestId that = (NewCardRequestId) o;
			return Objects.equals(id, that.id);
		}

		@Override
		public int hashCode() {
			return Objects.hash(id);
		}
	}
}