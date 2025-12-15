package canteen.card;

import org.salespointframework.useraccount.UserAccount;
import org.jmolecules.ddd.types.AggregateRoot;
import org.jmolecules.ddd.types.Identifier;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Entity
public class ChipCard implements AggregateRoot<ChipCard, ChipCard.ChipCardId> {

	@EmbeddedId
	private ChipCardId id;

	@Column(unique = true)
	@NotNull
	private String cardIdentifier;

	@OneToOne
	@NotNull
	private UserAccount userAccount;

	protected ChipCard() {}

	public ChipCard(String cardIdentifier, UserAccount userAccount) {
		this.id = ChipCardId.of(UUID.randomUUID());
		this.cardIdentifier = cardIdentifier;
		this.userAccount = userAccount;
	}

	@Override
	public ChipCardId getId() { return id; }
	public String getCardIdentifier() { return cardIdentifier; }
	public UserAccount getUserAccount() { return userAccount; }

	public static class ChipCardId implements Identifier, Serializable {

		private static final long serialVersionUID = 1L;

		private final UUID id;

		protected ChipCardId() {
			this.id = null;
		}

		private ChipCardId(UUID id) {
			this.id = id;
		}

		public static ChipCardId of(UUID id) {
			return new ChipCardId(id);
		}

		@Override
		public boolean equals(Object o) {
			if (this == o) return true;
			if (o == null || getClass() != o.getClass()) return false;
			ChipCardId that = (ChipCardId) o;
			return Objects.equals(id, that.id);
		}

		@Override
		public int hashCode() {
			return Objects.hash(id);
		}
	}
}