package kickstart.menu;

import jakarta.persistence.*;
import org.jmolecules.ddd.types.Identifier;
import org.salespointframework.core.AbstractAggregateRoot;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

@Entity
public class MenuEntry extends AbstractAggregateRoot<MenuEntry.MenuEntryIdentifier> {

 	private @EmbeddedId MenuEntryIdentifier id = new MenuEntryIdentifier();

	@ManyToOne
	private Dish dish;
	@Temporal(TemporalType.DATE)
	@DateTimeFormat(pattern="dd-MM-yyyy")
	LocalDate date;

	public MenuEntry(Dish dish, Day day) {
		this.dish = dish;
		this.date = day.getDate();
	}

	public MenuEntry() {
	}

	public MenuEntryIdentifier getId() {
		return id;
	}

	public Dish getDish() {
		return dish;
	}

	public Day getServeDay() {
		return new Day(date);
	}

	public LocalDate getDate() { return date; }

	@Override
	public boolean equals(Object obj) {

		if (obj == this) {
			return true;
		}

		if (!(obj instanceof MenuEntry that)) {
			return false;
		}

		return this.id.equals(that.id);
	}

	@Embeddable
	public static final class MenuEntryIdentifier implements Identifier, Serializable {
		private final UUID identifier;

		public MenuEntryIdentifier() {
			this.identifier = UUID.randomUUID();
		}

		public MenuEntryIdentifier(UUID identifier) {
			this.identifier = identifier;
		}

		@Override
		public String toString() {
			return identifier.toString();
		}

		@Override
		public int hashCode() {

			final int prime = 31;
			int result = 1;

			result = prime * result + (identifier == null ? 0 : identifier.hashCode());

			return result;
		}

		@Override
		public boolean equals(Object obj) {

			if (obj == this) {
				return true;
			}

			if (!(obj instanceof MenuEntry.MenuEntryIdentifier that)) {
				return false;
			}

			return this.identifier.equals(that.identifier);
		}
	}
}
